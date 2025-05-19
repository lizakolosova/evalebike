package kdg.be.evalebike.service.implementation;

import kdg.be.evalebike.domain.*;
import kdg.be.evalebike.exception.NotFoundException;
import kdg.be.evalebike.repository.*;
import kdg.be.evalebike.service.TestApiService;
import kdg.be.evalebike.service.TestExecutionService;
import kdg.be.evalebike.webapi.dto.test.MinimalTestRequestDTO;
import kdg.be.evalebike.webapi.dto.test.TestRequestDTO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;

import java.sql.Timestamp;
import java.util.*;
import java.util.concurrent.atomic.AtomicReference;

@Slf4j
@Service
@Transactional
public class TestApiServiceImpl implements TestApiService {

    private final RestTemplate restTemplate = new RestTemplate();
    private final String API_URL = "https://testbench.raoul.dev/api/test";
    private final String X_KEY = "37bf9b6d-506d-477d-822d-31f794bb297a";

    private final AtomicReference<String> testId = new AtomicReference<>();
    private final AtomicReference<TestRequestDTO> testData = new AtomicReference<>();
    private final AtomicReference<Long> bikeIdsave = new AtomicReference<>();

    private final TestExecutionService testExecutionService;
    private final TestResultRepository testResultRepository;
    private final BikeTestExecutionRepository bikeTestExecutionRepository;
    private final TestCriteriaRepository testCriteriaRepository;
    private final BikeRepository bikeRepository;

    public TestApiServiceImpl(TestExecutionService testExecutionService, TestResultRepository testResultRepository,
                           BikeTestExecutionRepository bikeTestExecutionRepository,
                           TestCriteriaRepository testCriteriaRepository,
                           BikeRepository bikeRepository) {
        this.testExecutionService = testExecutionService;
        this.testResultRepository = testResultRepository;
        this.bikeTestExecutionRepository = bikeTestExecutionRepository;
        this.testCriteriaRepository = testCriteriaRepository;
        this.bikeRepository = bikeRepository;
    }

    public TestRequestDTO getFullDTO(MinimalTestRequestDTO dto){
        TestRequestDTO dt = new TestRequestDTO();
        dt.setBenchId(dto.benchId());
        dt.setBikeId(dto.bikeId());
        dt.setTestType(dto.testType());

        Bike bike = bikeRepository.getById(dto.bikeId());
        dt.setBatteryCapacity(bike.getBatteryCapacity());
        dt.setEngineTorque(bike.getEngineTorque());
        dt.setMaxSupport(bike.getMaxSupport());
        dt.setEnginePowerMax(bike.getEnginePowerMax());
        dt.setEnginePowerNominal(bike.getEnginePowerNominal());
        return dt;
    }

    @Override
    public ResponseEntity<String> sendDoneRequest(MinimalTestRequestDTO testR) {
        TestRequestDTO testRequest = getFullDTO(testR);
        testData.set(testRequest);
        bikeIdsave.set(testRequest.getBikeId().longValue());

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
            ResponseEntity<Map> response = restTemplate.exchange(
                    API_URL,
                    HttpMethod.POST,
                    new HttpEntity<>(requestBody, headers),
                    Map.class
            );

            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                String receivedId = (String) response.getBody().get("id");
                testId.set(receivedId);
                return ResponseEntity.ok("Request sent successfully. Test ID: " + receivedId);
            }
            return ResponseEntity.status(response.getStatusCode()).body("Failed to send request.");
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error connecting to external API: " + e.getMessage());
        }
    }

    @Override
    public Map<String, Object> getTechnicianTestResult(Integer id) {
        Map<String, Object> response = new HashMap<>();
        BikeTestExecution testExecution = bikeTestExecutionRepository.findByIdWithBikeAndCustomer(id);
        if (testExecution == null) return null;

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
        }

        return response;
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
        return deviation<= 1.5 ? "Good" : "Bad";
    }

    @Override
    public ResponseEntity<Map<String, Object>> getTestReport() {
        TestRequestDTO testRequest = testData.get();
        String id = testId.get();

        if (testRequest == null || id == null) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("error", "Test data or Test ID not found."));
        }

        HttpHeaders headers = new HttpHeaders();
        headers.set("X-Api-Key", X_KEY);
        String url = API_URL + "/" + id + "/report";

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
            }//find timestamp column
        }

        BikeTestExecution execution = testExecutionService.saveTestExecution(testRequest);

        for (int i = 1; i < lines.length; i++) {
            String[] values = lines[i].split(",");

            Date rowTimestamp = null;
            if (timestampIndex != -1 && timestampIndex < values.length) {
                try {
                    rowTimestamp = Timestamp.valueOf(values[timestampIndex].replace("T", " "));
                } catch (IllegalArgumentException e) {
                    System.out.println("Invalid timestamp:: " + values[timestampIndex]);
                }
            }

            for (int j = 0; j < criteriaNames.length; j++) {
                String criteriaName = criteriaNames[j].trim();

                // Skip the timestamp column from being stored as a criterion
                if ("timestamp".equalsIgnoreCase(criteriaName)) continue;

                String rawValue = j < values.length ? values[j] : "";
                if (rawValue == null || rawValue.isBlank() || rawValue.equalsIgnoreCase("null")) {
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
                result.setValue(from(rawValue));
                result.setTimestamp(rowTimestamp);

                testResultRepository.save(result);
            }
        }

        Bike bike = bikeRepository.findById(bikeIdsave.get().intValue()).orElseThrow();
        Customer customer = bike.getCustomer();

        Map<String, Object> responseData = new HashMap<>();
        responseData.put("csvData", csvData);
        responseData.put("bikeInfo", String.format("Brand: %s\nMotor Type: %s", bike.getBrand(), bike.getMotorType()));
        responseData.put("customerInfo", String.format("Name: %s %s", customer.getName(), customer.getSurname()));

        return ResponseEntity.ok(responseData);
    }

    public Double from(String raw){
        if(raw.equalsIgnoreCase("false"))return 0.0;
        if(raw.equalsIgnoreCase("true"))return 1.0;
        return Double.parseDouble(raw);
    }

    @Override
    public ResponseEntity<String> getTestId() {
        String id = testId.get();
        return id != null ? ResponseEntity.ok(id) : ResponseEntity.status(HttpStatus.NOT_FOUND).body("No test ID available.");
    }

    @Override
    public ResponseEntity<Map<String, Object>> checkTestStatus() {
        String currentTestId = testId.get();
        if (currentTestId == null) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("error", "Test ID is not available."));
        }

        HttpHeaders headers = new HttpHeaders();
        headers.set("X-Api-Key", X_KEY);
        String url = API_URL + "/" + currentTestId;

        try {
            ResponseEntity<Map> response = restTemplate.exchange(url, HttpMethod.GET, new HttpEntity<>(headers), Map.class);
            Map<String, Object> body = response.getBody();
            boolean completed = body != null && "completed".equalsIgnoreCase(String.valueOf(body.get("state")));
            return ResponseEntity.ok(Map.of("completed", completed, "benchId", testData.get().getBenchId()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of("error", e.getMessage()));
        }
    }

    @Override
    public Map<String, Object> getTestCsv() {
        Map<String, Object> result = new HashMap<>();
        try {
            // Step 1: Get the test ID
            HttpHeaders headers = new HttpHeaders();
            headers.set("X-Api-Key", X_KEY);
            HttpEntity<Void> request = new HttpEntity<>(headers);

            String testIdUrl = "http://localhost:8080/api/get-test-id";
            ResponseEntity<String> response = restTemplate.exchange(testIdUrl, HttpMethod.GET, request, String.class);
            log.info("Response from API: {}", response.getBody());

            if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
                String testId = response.getBody();

                // Step 2: Fetch the CSV report
                String url = API_URL + "/" + testId + "/report";
                ResponseEntity<String> csvResponse = restTemplate.exchange(url, HttpMethod.GET, request, String.class);
                log.info("Response from API part 2: {}", csvResponse.getBody());

                if (csvResponse.getStatusCode() == HttpStatus.OK) {
                    result.put("csvData", csvResponse.getBody());
                } else {
                    result.put("error", "Failed to fetch the CSV report.");
                }
            } else {
                result.put("error", "Failed to get test ID.");
            }
        } catch (Exception e) {
            result.put("error", "Error fetching the data: " + e.getMessage());
        }

        return result;
    }


}
