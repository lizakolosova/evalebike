package kdg.be.evalebike.service.implementation;

import kdg.be.evalebike.domain.*;
import kdg.be.evalebike.exception.NotFoundException;
import kdg.be.evalebike.repository.*;
import kdg.be.evalebike.service.TestService;
import kdg.be.evalebike.service.TestExecutionService;
import kdg.be.evalebike.webapi.dto.test.MinimalTestRequestDTO;
import kdg.be.evalebike.webapi.dto.test.TestMapper;
import kdg.be.evalebike.webapi.dto.test.TestRequestDTO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;

import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.atomic.AtomicReference;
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
                           BikeRepository bikeRepository, TestMapper testMapper, BikeFunctionalCheckRepository functioanlrepo) {
        this.testExecutionService = testExecutionService;
        this.testResultRepository = testResultRepository;
        this.bikeTestExecutionRepository = bikeTestExecutionRepository;
        this.testCriteriaRepository = testCriteriaRepository;
        this.bikeRepository = bikeRepository;
        this.testMapper = testMapper;
        this.functionalCheckRepository=functioanlrepo;
    }

    @Override
    public ResponseEntity<Integer> sendDoneRequest(MinimalTestRequestDTO testR) {
        TestRequestDTO testRequest = testMapper.toDTO(testR);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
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
            // Send the test request to the external API
            ResponseEntity<Map> response = restTemplate.exchange(
                    API_URL,
                    HttpMethod.POST,
                    new HttpEntity<>(requestBody, headers),
                    Map.class
            );

            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                String receivedExternalTestId = (String) response.getBody().get("id");

                BikeTestExecution execution = new BikeTestExecution();
                BikeTestType testType = testExecutionService.getTestTypeByName(testRequest.getTestType());
                execution.setTestType(testType);
                execution.setBike(bikeRepository.findById(testRequest.getBikeId().intValue())
                        .orElseThrow(() -> new NotFoundException("Bike not found with ID: " + testRequest.getBikeId())));
                execution.setExecutedAt(LocalDateTime.now());
                execution.setExternalTestId(receivedExternalTestId);

                execution.setBenchId(testRequest.getBenchId().intValue());

                BikeTestExecution savedExecution = bikeTestExecutionRepository.save(execution);

                return ResponseEntity.ok(savedExecution.getId());
            }
            return ResponseEntity.status(response.getStatusCode()).body(null);
        } catch (Exception e) {
            log.error("Error connecting to external API or saving test execution: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(null);
        }
    }
    @Override
    public Map<String, Object> getTechnicianTestResult(Integer id) {
        Map<String, Object> response = new HashMap<>();
        BikeTestExecution testExecution = bikeTestExecutionRepository.findByIdWithBikeAndCustomer(id);
        if (testExecution == null) {
            return null;
        }

        List<BikeTestResult> testResults = testResultRepository.findByBikeTestExecutionFetch(testExecution);

        if (testResults.isEmpty()) {
            response.put("error", "No results found for test execution ID " + id);
        } else {
            List<Map<String, String>> resultData = new ArrayList<>();
            for (BikeTestResult result : testResults) {
                Map<String, String> resultMap = new HashMap<>();
                resultMap.put("column", result.getBikeTestCriteria().getCriteria());
                resultMap.put("value", String.valueOf(result.getValue()));
                resultMap.put("timestamp", result.getTimestamp().toString());
                resultData.add(resultMap);
            }

            response.put("testReport", String.format(
                    "Test Type: %s\nExecution ID: %d\n",
                    testExecution.getTestType().getTestName(),
                    testExecution.getId()
            ));
            Bike bike = testExecution.getBike();

            double deviation = calculateDeviation(testExecution);

            response.put("deviationVibration", deviation);
            response.put("resultData", resultData);

            Customer customer = bike.getCustomer();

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
            //BikeFunctionalCheck latestFunctionalCheck = functionalCheckRepository.findLatestCheckWithComponentStatuses(bike.getId());
            //List<BikeComponentStatus> componentStatuses = new ArrayList<>();
            //if (latestFunctionalCheck != null) {
            //    componentStatuses = latestFunctionalCheck.getComponentStatuses();
            //}
            //response.put("functionalChecks", componentStatuses);
        }

        return response;
    }
    private String mapInspectionResultToString(Integer value) {
        if (value == null) return "N/A";
        switch (value) {
            case 0: return "- (Very Bad)";
            case 1: return "- (Very Bad)"; // Assuming 0 and 1 map to the same
            case 2: return "- (Bad)";
            case 3: return "**** (Neutral)";
            case 4: return "+ (Good)";
            case 5: return "++ (Very Good)";
            case 6: return "n.v.t (Not Applicable)";
            default: return "Unknown";
        }
    }

    public double calculateDeviation(BikeTestExecution testExecution){
        List<BikeTestResult> horizontal = testResultRepository.findByExecutionAndCriteriaFetch(testExecution,
                testCriteriaRepository.findByCriteria("horizontalInclination")
                        .orElseThrow(() -> new NotFoundException("horizontalInclination criteria not found")));

        List<BikeTestResult> vertical = testResultRepository.findByExecutionAndCriteriaFetch(testExecution,
                testCriteriaRepository.findByCriteria("verticalInclination")
                        .orElseThrow(() -> new NotFoundException("verticalInclination criteria not found")));


        Bike bike = testExecution.getBike();

        double maxHorizontal = horizontal.stream()
                .mapToDouble(BikeTestResult::getValue)
                .max().orElse(0);


        double minHorizontal = horizontal.stream()
                .mapToDouble(BikeTestResult::getValue)
                .min().orElse(0);

        double maxVertical = vertical.stream()
                .mapToDouble(BikeTestResult::getValue)
                .max().orElse(0);

        double minVertical = vertical.stream()
                .mapToDouble(BikeTestResult::getValue)
                .min().orElse(0);


        double healthyRange = bike.getVibrMax() - bike.getVibrMin();

        double deviationHorizontal = (maxHorizontal - minHorizontal) / healthyRange;
        double deviationVertical = (maxVertical - minVertical) / healthyRange;

        return (deviationHorizontal + deviationVertical) / 2.0;
    }

    public String getGradeBasedOff(double deviation){
        return deviation <= 1.5 ? "Good" : "Bad";
    }

    @Override
    public ResponseEntity<Map<String, Object>> getTestReport(Integer testExecutionId) {
        BikeTestExecution execution = bikeTestExecutionRepository.findById(testExecutionId)
                .orElseThrow(() -> new NotFoundException("Test Execution not found with ID: " + testExecutionId));

        String externalTestId = execution.getExternalTestId();

        if (externalTestId == null) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("error", "External Test ID not found for execution " + testExecutionId));
        }

        HttpHeaders headers = new HttpHeaders();
        headers.set("X-Api-Key", X_KEY);
        String url = API_URL + "/" + externalTestId + "/report";

        ResponseEntity<String> response = restTemplate.exchange(url, HttpMethod.GET, new HttpEntity<>(headers), String.class);

        String csvData = response.getBody();
        if (csvData == null || csvData.isBlank()) {
            return ResponseEntity.status(HttpStatus.NO_CONTENT).body(Map.of("error", "No CSV data received."));
        }

        String[] lines = csvData.split("\n");
        if (lines.length < 2) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("error", "Invalid CSV format."));
        }

        String[] criteriaNames = lines[0].split(",");
        int timestampIndex = -1;

        for (int i = 0; i < criteriaNames.length; i++) {
            if ("timestamp".equalsIgnoreCase(criteriaNames[i].trim())) {
                timestampIndex = i;
                break;
            }
        }

        // Process and save each row of CSV data as BikeTestResult
        for (int i = 1; i < lines.length; i++) {
            String[] values = lines[i].split(",");

            Date rowTimestamp = null;
            if (timestampIndex != -1 && timestampIndex < values.length) {
                try {
                    rowTimestamp = Timestamp.valueOf(values[timestampIndex].replace("T", " "));
                } catch (IllegalArgumentException e) {
                    log.error("Invalid timestamp format for value: {} in test execution {}", values[timestampIndex], testExecutionId, e);
                }
            }

            for (int j = 0; j < criteriaNames.length; j++) {
                String criteriaName = criteriaNames[j].trim();

                if ("timestamp".equalsIgnoreCase(criteriaName)) continue; // Skip timestamp column

                String rawValue = j < values.length ? values[j] : "";
                if (rawValue == null || rawValue.isBlank() || rawValue.equalsIgnoreCase("null")) {
                    continue; // Skip empty or null values
                }

                // Find or create BikeTestCriteria
                BikeTestCriteria criteria = testCriteriaRepository.findByCriteria(criteriaName)
                        .orElseGet(() -> {
                            BikeTestCriteria newCriteria = new BikeTestCriteria();
                            newCriteria.setCriteria(criteriaName);
                            return testCriteriaRepository.save(newCriteria);
                        });

                BikeTestResult result = new BikeTestResult();
                result.setBikeTestExecution(execution); // Link to the current execution
                result.setBikeTestCriteria(criteria);
                result.setValue(from(rawValue)); // Convert raw string value to Double
                result.setTimestamp(rowTimestamp);

                testResultRepository.save(result);
            }
        }

        Bike bike = execution.getBike(); // Get bike from the loaded execution
        Customer customer = bike.getCustomer();

        Map<String, Object> responseData = new HashMap<>();
        responseData.put("csvData", csvData);
        responseData.put("bikeInfo", String.format("Brand: %s\nMotor Type: %s", bike.getBrand(), bike.getMotorType()));
        responseData.put("customerInfo", String.format("Name: %s %s", customer.getName(), customer.getSurname()));

        return ResponseEntity.ok(responseData);
    }

    public Double from(String raw){
        if(raw.equalsIgnoreCase("false")) return 0.0;
        if(raw.equalsIgnoreCase("true")) return 1.0;
        return Double.parseDouble(raw);
    }

    @Override
    public ResponseEntity<Map<String, Object>> checkTestStatus(Integer testExecutionId) {
        BikeTestExecution execution = bikeTestExecutionRepository.findById(testExecutionId)
                .orElseThrow(() -> new NotFoundException("Test Execution not found with ID: " + testExecutionId));

        String externalTestId = execution.getExternalTestId();
        if (externalTestId == null) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("error", "External Test ID is not available for execution " + testExecutionId));
        }

        HttpHeaders headers = new HttpHeaders();
        headers.set("X-Api-Key", X_KEY);
        String url = API_URL + "/" + externalTestId;

        try {
            ResponseEntity<Map> response = restTemplate.exchange(url, HttpMethod.GET, new HttpEntity<>(headers), Map.class);
            Map<String, Object> body = response.getBody();
            boolean completed = body != null && "completed".equalsIgnoreCase(String.valueOf(body.get("state")));

            Long benchId = Long.valueOf(execution.getBenchId());

            return ResponseEntity.ok(Map.of("completed", completed, "benchId", benchId));
        } catch (Exception e) {
            log.error("Error checking test status for execution {}: {}", testExecutionId, e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of("error", e.getMessage()));
        }
    }
}
