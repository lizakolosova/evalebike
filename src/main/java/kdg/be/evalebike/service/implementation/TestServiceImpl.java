package kdg.be.evalebike.service.implementation; // Keeping package for context, though it's no longer a "service" in the Spring sense

import jakarta.transaction.Transactional;
import kdg.be.evalebike.domain.*;
import kdg.be.evalebike.exception.NotFoundException;
import kdg.be.evalebike.repository.*;
import kdg.be.evalebike.service.TestExecutionService; // Still depends on this service
import kdg.be.evalebike.service.TestService;
import kdg.be.evalebike.webapi.dto.test.MinimalTestRequestDTO;
import kdg.be.evalebike.webapi.dto.test.TestMapper;
import kdg.be.evalebike.webapi.dto.test.TestRequestDTO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException; // Keeping specific exceptions for clarity
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestTemplate;

import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.*;

@Slf4j
@Service
@Transactional
public class TestServiceImpl implements TestService {

    private final RestTemplate restTemplate = new RestTemplate();
    private final String API_URL = "https://testbench.raoul.dev/api/test";
    private final String X_KEY = "37bf9b6d-506d-477d-822d-31f794bb297a";

    private final TestExecutionService testExecutionService;
    private final TestResultRepository testResultRepository;
    private final BikeTestExecutionRepository bikeTestExecutionRepository;
    private final TestCriteriaRepository testCriteriaRepository;
    private final BikeRepository bikeRepository;
    private final BikeFunctionalCheckRepository functionalCheckRepository;
    private final TestMapper testMapper;

    public TestServiceImpl(TestExecutionService testExecutionService, TestResultRepository testResultRepository,
                     BikeTestExecutionRepository bikeTestExecutionRepository, TestCriteriaRepository testCriteriaRepository,
                     BikeRepository bikeRepository, TestMapper testMapper, BikeFunctionalCheckRepository functionalRepo) {
        this.testExecutionService = testExecutionService;
        this.testResultRepository = testResultRepository;
        this.bikeTestExecutionRepository = bikeTestExecutionRepository;
        this.testCriteriaRepository = testCriteriaRepository;
        this.bikeRepository = bikeRepository;
        this.testMapper = testMapper;
        this.functionalCheckRepository = functionalRepo;
    }

    @Override
    public Integer sendDoneRequest(MinimalTestRequestDTO minimalTestRequestDTO) {
        TestRequestDTO testRequest = testMapper.toDTO(minimalTestRequestDTO);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(org.springframework.http.MediaType.APPLICATION_JSON); // Use full path here
        headers.set("X-Api-Key", X_KEY);

        Map<String, Object> requestBody = Map.of(
                "type", testRequest.getTestType().toUpperCase(),
                "batteryCapacity", testRequest.getBatteryCapacity(),
                "maxSupport", testRequest.getMaxSupport(),
                "enginePowerMax", testRequest.getEnginePowerMax(),
                "enginePowerNominal", testRequest.getEnginePowerNominal(),
                "engineTorque", testRequest.getEngineTorque()
        );

        try {

            org.springframework.http.ResponseEntity<Map> response = restTemplate.exchange( // Use full path here
                    API_URL,
                    org.springframework.http.HttpMethod.POST, // Use full path here
                    new org.springframework.http.HttpEntity<>(requestBody, headers), // Use full path here
                    Map.class
            );

            String receivedExternalTestId = (String) response.getBody().get("id");
            if (receivedExternalTestId == null || receivedExternalTestId.isBlank()) {
                log.error("External API response missing 'id' for test request: {}", minimalTestRequestDTO);
                throw new RuntimeException("External API response did not contain an external test ID.");
            }

            BikeTestExecution execution = new BikeTestExecution();
            BikeTestType testType = testExecutionService.getTestTypeByName(testRequest.getTestType());
            execution.setTestType(testType);
            execution.setBike(bikeRepository.findById(testRequest.getBikeId().intValue())
                    .orElseThrow(() -> new NotFoundException("Bike not found with ID: " + testRequest.getBikeId())));
            execution.setExecutedAt(LocalDateTime.now());
            execution.setExternalTestId(receivedExternalTestId);
            execution.setBenchId(testRequest.getBenchId().intValue());

            BikeTestExecution savedExecution = bikeTestExecutionRepository.save(execution);
            return savedExecution.getId();

        } catch (HttpClientErrorException | HttpServerErrorException e) {
            log.error("HTTP error during external API call for test request: {}. Status: {}, Response: {}",
                    minimalTestRequestDTO, e.getStatusCode(), e.getResponseBodyAsString(), e);
            throw new RuntimeException("External API communication error: " + e.getMessage(), e);
        } catch (ResourceAccessException e) {
            log.error("Network error during external API call for test request: {}", minimalTestRequestDTO, e);
            throw new RuntimeException("Network error connecting to external API: " + e.getMessage(), e);
        } catch (Exception e) {
            log.error("Error processing external API response or saving test execution for request: {}", minimalTestRequestDTO, e);
            throw new RuntimeException("Failed to process test request: " + e.getMessage(), e);
        }
    }

    @Override
    public Map<String, Object> getTechnicianTestResult(Integer id) {
        BikeTestExecution testExecution = bikeTestExecutionRepository.findByIdWithBikeAndCustomer(id);
        if (testExecution == null) {
            throw new NotFoundException("Test execution not found with ID: " + id);
        }

        List<BikeTestResult> testResults = testResultRepository.findByBikeTestExecutionFetch(testExecution);

        if (testResults.isEmpty()) {
            throw new RuntimeException("No results found for test execution ID " + id);
        }

        List<Map<String, String>> resultData = new ArrayList<>();
        for (BikeTestResult result : testResults) {
            Map<String, String> resultMap = new HashMap<>();
            resultMap.put("column", result.getBikeTestCriteria().getCriteria());
            resultMap.put("value", String.valueOf(result.getValue()));
            resultMap.put("timestamp", result.getTimestamp().toString());
            resultData.add(resultMap);
        }

        Bike bike = testExecution.getBike();
        Customer customer = bike.getCustomer();
        double deviation = calculateDeviation(testExecution);

        Map<String, Object> response = new HashMap<>();
        response.put("testReport", String.format(
                "Test Type: %s\nExecution ID: %d\n",
                testExecution.getTestType().getTestName(),
                testExecution.getId()
        ));
        response.put("deviationVibration", deviation);
        response.put("resultData", resultData);
        response.put("customer", Map.of(
                "name", customer.getName() + " " + customer.getSurname(),
                "phoneNumber", customer.getPhoneNumber()
        ));
        response.put("bike", Map.of(
                "brand", bike.getBrand(),
                "motorType", bike.getMotorType(),
                "description", bike.getDescription()
        ));

        Map<String, String> formattedInspectionResults = new HashMap<>();
        if (bike.getInspectionResults() != null) {
            bike.getInspectionResults().forEach((key, value) ->
                    formattedInspectionResults.put(key, mapInspectionResultToString((Integer) value))
            );
        }
        response.put("inspectionResults", formattedInspectionResults);

        return response;
    }

    private String mapInspectionResultToString(Integer value) {
        if (value == null) return "N/A";
        return switch (value) {
            case 0, 1 -> "- (Very Bad)";
            case 2 -> "- (Bad)";
            case 3 -> "**** (Neutral)";
            case 4 -> "+ (Good)";
            case 5 -> "++ (Very Good)";
            case 6 -> "n.v.t (Not Applicable)";
            default -> "Unknown";
        };
    }

    public double calculateDeviation(BikeTestExecution testExecution) {
        BikeTestCriteria horizontalCriteria = testCriteriaRepository.findByCriteria("horizontalInclination")
                .orElseThrow(() -> new NotFoundException("horizontalInclination criteria not found"));
        List<BikeTestResult> horizontal = testResultRepository.findByExecutionAndCriteriaFetch(testExecution, horizontalCriteria);

        BikeTestCriteria verticalCriteria = testCriteriaRepository.findByCriteria("verticalInclination")
                .orElseThrow(() -> new NotFoundException("verticalInclination criteria not found"));
        List<BikeTestResult> vertical = testResultRepository.findByExecutionAndCriteriaFetch(testExecution, verticalCriteria);

        Bike bike = testExecution.getBike();

        double maxHorizontal = horizontal.stream().mapToDouble(BikeTestResult::getValue).max().orElse(0.0);
        double minHorizontal = horizontal.stream().mapToDouble(BikeTestResult::getValue).min().orElse(0.0);
        double maxVertical = vertical.stream().mapToDouble(BikeTestResult::getValue).max().orElse(0.0);
        double minVertical = vertical.stream().mapToDouble(BikeTestResult::getValue).min().orElse(0.0);

        double healthyRange = bike.getVibrMax() - bike.getVibrMin();

        if (healthyRange <= 0) {
            log.warn("Healthy range for bike ID {} is non-positive ({}). Cannot calculate deviation accurately.", bike.getId(), healthyRange);
            return 0.0;
        }

        double deviationHorizontal = (maxHorizontal - minHorizontal) / healthyRange;
        double deviationVertical = (maxVertical - minVertical) / healthyRange;

        return (deviationHorizontal + deviationVertical) / 2.0;
    }

    public String getGradeBasedOff(double deviation) {
        return deviation <= 1.5 ? "Good" : "Bad";
    }

    @Override
    public Map<String, Object> getTestReport(Integer testExecutionId) {
        BikeTestExecution execution = bikeTestExecutionRepository.findById(testExecutionId)
                .orElseThrow(() -> new NotFoundException("Test Execution not found with ID: " + testExecutionId));

        String externalTestId = execution.getExternalTestId();
        if (externalTestId == null || externalTestId.isBlank()) {
            throw new RuntimeException("External Test ID not found for execution " + testExecutionId);
        }

        HttpHeaders headers = new HttpHeaders();
        headers.set("X-Api-Key", X_KEY);
        String url = API_URL + "/" + externalTestId + "/report";

        String csvData;
        try {
            org.springframework.http.ResponseEntity<String> response = restTemplate.exchange(url, org.springframework.http.HttpMethod.GET, new org.springframework.http.HttpEntity<>(headers), String.class);
            csvData = response.getBody();
            if (csvData == null || csvData.isBlank()) {
                throw new RuntimeException("No CSV data received from external API for execution " + testExecutionId);
            }
        } catch (HttpClientErrorException | HttpServerErrorException e) {
            log.error("HTTP error fetching external report for execution {}. Status: {}, Response: {}",
                    testExecutionId, e.getStatusCode(), e.getResponseBodyAsString(), e);
            throw new RuntimeException("Failed to fetch external test report: " + e.getMessage(), e);
        } catch (ResourceAccessException e) {
            log.error("Network error fetching external report for execution {}: {}", testExecutionId, e);
            throw new RuntimeException("Network error fetching external test report: " + e.getMessage(), e);
        } catch (Exception e) {
            log.error("Error fetching external report for execution {}: {}", testExecutionId, e.getMessage(), e);
            throw new RuntimeException("Failed to fetch external test report: " + e.getMessage(), e);
        }

        String[] lines = csvData.split("\n");
        if (lines.length < 2) {
            throw new RuntimeException("Invalid CSV format received for test execution " + testExecutionId + ": " + csvData);
        }

        String[] criteriaNames = lines[0].split(",");
        int timestampIndex = -1;

        for (int i = 0; i < criteriaNames.length; i++) {
            if ("timestamp".equalsIgnoreCase(criteriaNames[i].trim())) {
                timestampIndex = i;
                break;
            }
        }

        for (int i = 1; i < lines.length; i++) {
            String[] values = lines[i].split(",");

            Date rowTimestamp = null;
            if (timestampIndex != -1 && timestampIndex < values.length) {
                try {
                    rowTimestamp = Timestamp.valueOf(values[timestampIndex].replace("T", " "));
                } catch (IllegalArgumentException e) {
                    log.warn("Invalid timestamp format for value: {} in test execution {}. Skipping timestamp for this row.", values[timestampIndex], testExecutionId, e);
                }
            }

            for (int j = 0; j < criteriaNames.length; j++) {
                String criteriaName = criteriaNames[j].trim();
                if ("timestamp".equalsIgnoreCase(criteriaName)) continue;

                String rawValue = (j < values.length) ? values[j] : "";
                if (rawValue.isBlank() || rawValue.equalsIgnoreCase("null")) {
                    continue;
                }

                BikeTestCriteria criteria = testCriteriaRepository.findByCriteria(criteriaName)
                        .orElseGet(() -> {
                            BikeTestCriteria newCriteria = new BikeTestCriteria();
                            newCriteria.setCriteria(criteriaName);
                            return testCriteriaRepository.save(newCriteria);
                        });

                BikeTestResult result = new BikeTestResult();
                result.setBikeTestExecution(execution);
                result.setBikeTestCriteria(criteria);
                result.setValue(parseRawValueToDouble(rawValue));
                result.setTimestamp(rowTimestamp);

                testResultRepository.save(result);
            }
        }

        Bike bike = execution.getBike();
        Customer customer = bike.getCustomer();

        Map<String, Object> responseData = new HashMap<>();
        responseData.put("csvData", csvData);
        responseData.put("bikeInfo", String.format("Brand: %s\nMotor Type: %s", bike.getBrand(), bike.getMotorType()));
        responseData.put("customerInfo", String.format("Name: %s %s", customer.getName(), customer.getSurname()));

        return responseData;
    }

    public Double parseRawValueToDouble(String raw) {
        if (raw == null) {
            throw new IllegalArgumentException("Raw value cannot be null.");
        }
        return switch (raw.toLowerCase()) {
            case "false" -> 0.0;
            case "true" -> 1.0;
            default -> Double.parseDouble(raw);
        };
    }

    @Override
    public Map<String, Object> checkTestStatus(Integer testExecutionId) {
        BikeTestExecution execution = bikeTestExecutionRepository.findById(testExecutionId)
                .orElseThrow(() -> new NotFoundException("Test Execution not found with ID: " + testExecutionId));

        String externalTestId = execution.getExternalTestId();
        if (externalTestId == null || externalTestId.isBlank()) {
            throw new RuntimeException("External Test ID is not available for execution " + testExecutionId);
        }

        HttpHeaders headers = new HttpHeaders();
        headers.set("X-Api-Key", X_KEY);
        String url = API_URL + "/" + externalTestId;

        try {
            org.springframework.http.ResponseEntity<Map> response = restTemplate.exchange(url, org.springframework.http.HttpMethod.GET, new org.springframework.http.HttpEntity<>(headers), Map.class);
            Map<String, Object> body = response.getBody();
            boolean completed = body != null && "completed".equalsIgnoreCase(String.valueOf(body.get("state")));

            Long benchId = Long.valueOf(execution.getBenchId());

            return Map.of("completed", completed, "benchId", benchId);
        } catch (HttpClientErrorException | HttpServerErrorException e) {
            log.error("HTTP error checking test status for execution {}. Status: {}, Response: {}",
                    testExecutionId, e.getStatusCode(), e.getResponseBodyAsString(), e);
            throw new RuntimeException("Failed to check test status: " + e.getMessage(), e);
        } catch (ResourceAccessException e) {
            log.error("Network error checking test status for execution {}: {}", testExecutionId, e);
            throw new RuntimeException("Network error checking test status: " + e.getMessage(), e);
        } catch (Exception e) {
            log.error("Error checking test status for execution {}: {}", testExecutionId, e.getMessage(), e);
            throw new RuntimeException("Failed to check test status: " + e.getMessage(), e);
        }
    }
}