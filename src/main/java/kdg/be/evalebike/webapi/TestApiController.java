package kdg.be.evalebike.webapi;

import kdg.be.evalebike.domain.*;
import kdg.be.evalebike.repository.BikeRepository;
import kdg.be.evalebike.repository.BikeTestExecutionRepository;
import kdg.be.evalebike.repository.TestCriteriaRepository;
import kdg.be.evalebike.repository.TestResultRepository;
import kdg.be.evalebike.service.TestExecutionService;
import kdg.be.evalebike.webapi.dto.test.TestRequestDTO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.*;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;

import java.util.*;
import java.util.concurrent.atomic.AtomicReference;

@Slf4j
@RestController
@RequestMapping("/api")
public class TestApiController {

    private final RestTemplate restTemplate = new RestTemplate();
    private final String API_URL = "https://testbench.raoul.dev/api/test";
    private final String X_KEY = "37bf9b6d-506d-477d-822d-31f794bb297a";

    private final AtomicReference<String> testId = new AtomicReference<>(); // Global variable for storing test ID
    //I'm not sure about the mappings here too
    private final AtomicReference<TestRequestDTO> testData = new AtomicReference<>(); // Store test data
    private final AtomicReference<Long> bikeIdsave = new AtomicReference<>();


    private final TestExecutionService testExecutionService;
    private final TestResultRepository testResultRepository;

    private final BikeTestExecutionRepository bikeTestExecutionRepository;
    private final TestCriteriaRepository bikeTestCriteriaRepository;
    private final BikeRepository bikeRepository;

    public TestApiController(TestExecutionService testExecutionService, TestResultRepository testResultRepository, BikeTestExecutionRepository bikeTestExecutionRepository
    , TestCriteriaRepository bikeTestCriteriaRepository, BikeRepository bikeRepository){
        this.testExecutionService=testExecutionService;
        this.testResultRepository=testResultRepository;
        this.bikeTestExecutionRepository=bikeTestExecutionRepository;
        this.bikeTestCriteriaRepository=bikeTestCriteriaRepository;
        this.bikeRepository=bikeRepository;
    }

    // POST method to handle the form submission
    @PostMapping("/send-done")
    public ResponseEntity<String> sendDoneRequest(@RequestBody TestRequestDTO testRequest) {
        // Store the test data atomically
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

        HttpEntity<Map<String, Object>> request = new HttpEntity<>(requestBody, headers);

        try {
            // Make the external API call to start the test
            ResponseEntity<Map> response = restTemplate.exchange(API_URL, HttpMethod.POST, request, Map.class);

            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                String receivedId = (String) response.getBody().get("id");
                testId.set(receivedId); // Store test ID
                return ResponseEntity.ok("Request sent successfully. Test ID: " + receivedId);
            } else {
                return ResponseEntity.status(response.getStatusCode()).body("Failed to send request.");
            }
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Error connecting to external API: " + e.getMessage());
        }
    }

    @Transactional
    @GetMapping("/techniciantestresult/{id}")
    public Map<String, Object> getTechnicianTestResult(@PathVariable Integer id) {
        Map<String, Object> response = new HashMap<>();

        // Use the custom query to eagerly load the bike and customer
        BikeTestExecution testExecution = bikeTestExecutionRepository.findByIdWithBikeAndCustomer(id);//elsethrow gone ..
        if(testExecution == null)return null;

        List<BikeTestResult> testResults = testResultRepository.findByBikeTestExecutionFetch(testExecution);

        if (testResults.isEmpty()) {
            response.put("error", "No results found for test execution ID " + id);
        } else {
            // Create a test report string
            String testReport = String.format(
                    "Test Type: %s\nExecution ID: %d\n",
                    testExecution.getTestType().getTestName(),
                    testExecution.getId()
            );

            // Prepare the results in a list of maps (columns and values)
            List<Map<String, String>> resultData = new ArrayList<>();
            for (BikeTestResult result : testResults) {
                Map<String, String> resultMap = new HashMap<>();
                resultMap.put("column", result.getBikeTestCriteria().getCriteria());
                resultMap.put("value", String.valueOf(result.getValue()));
                resultData.add(resultMap);
            }

            response.put("testReport", testReport);
            response.put("resultData", resultData);  // Send the structured data

            // Access the eagerly loaded bike and customer details
            Bike bike = testExecution.getBike();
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


    //ONLY SHOWS LAST ENTRIES
//    @Transactional
//    @GetMapping("/techniciantestresult/{id}")
//    public Map<String, Object> getTechnicianTestResult(@PathVariable Integer id) {
//        Map<String, Object> response = new HashMap<>();
//
//        BikeTestExecution testExecution = bikeTestExecutionRepository.findById(id)
//                .orElseThrow(() -> new RuntimeException("Test execution not found"));
//
//        List<BikeTestResult> testResults = testResultRepository.findByBikeTestExecutionFetch(testExecution);
//
//        if (testResults.isEmpty()) {
//            response.put("error", "No results found for test execution ID " + id);
//        } else {
//            // Create a test report string
//            String testReport = String.format(
//                    "Test Type: %s\nExecution ID: %d\n",
//                    testExecution.getTestType().getTestName(),
//                    testExecution.getId()
//            );
//
//            // Use a Set to collect unique criteria names
//            Set<String> uniqueCriteria = new HashSet<>();
//            List<Map<String, String>> resultData = new ArrayList<>();
//
//            // Iterate over test results and ensure uniqueness
//            for (BikeTestResult result : testResults) {
//                String criterion = result.getBikeTestCriteria().getCriteria();
//                if (uniqueCriteria.add(criterion)) {
//                    Map<String, String> resultMap = new HashMap<>();
//                    resultMap.put("column", criterion);
//                    resultMap.put("value", String.valueOf(result.getValue()));
//                    resultData.add(resultMap);
//                }
//            }
//
//            response.put("testReport", testReport);
//            response.put("resultData", resultData);  // Send the structured data
//        }
//
//        return response;
//    }


    // GET method to retrieve and process the CSV data
    @Transactional
    @GetMapping("/test-report")
    public ResponseEntity<Map<String, Object>> getTestReport() {
        TestRequestDTO testRequest = testData.get();
        String id = testId.get();
        if (testRequest == null || id == null) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Collections.singletonMap("error", "Test data or Test ID not found."));
        }

        HttpHeaders headers = new HttpHeaders();
        headers.set("X-Api-Key", X_KEY);
        String url = API_URL + "/" + id + "/report";

        HttpEntity<Void> request = new HttpEntity<>(headers);
        ResponseEntity<String> responses = restTemplate.exchange(url, HttpMethod.GET, request, String.class);

        String csvData = responses.getBody();
        if (csvData == null || csvData.isBlank()) {
            return ResponseEntity.status(HttpStatus.NO_CONTENT).body(Collections.singletonMap("error", "No CSV data received."));
        }

        // Extract column names from first row (criteria)
        String[] lines = csvData.split("\n");
        if (lines.length < 2) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Collections.singletonMap("error", "Invalid CSV format."));
        }
        String[] criteriaNames = lines[0].split(",");

        // Save test execution
        BikeTestExecution execution = testExecutionService.saveTestExecution(testRequest);

        // Process data rows (starting from the second row, as the first row contains headers)
        for (int i = 1; i < lines.length; i++) {  // Start from index 1 to skip timestamp
            String[] values = lines[i].split(",");

            Map<String, Double> resultValues = new HashMap<>();

            for (int j = 1; j < criteriaNames.length; j++) {
                try {
                    resultValues.put(criteriaNames[j], Double.parseDouble(values[j]));

                    String criteriaName = criteriaNames[j];
                    BikeTestCriteria criteria = bikeTestCriteriaRepository.findByCriteria(criteriaName).get();
                    if (criteria == null) {
                        criteria = new BikeTestCriteria();
                        criteria.setCriteria(criteriaName);
                        bikeTestCriteriaRepository.save(criteria);
                    }

                    // Create a new BikeTestResult object
                    BikeTestResult result = new BikeTestResult();
                    result.setBikeTestExecution(execution);
                    result.setBikeTestCriteria(criteria);
                    result.setValue(String.valueOf(resultValues.get(criteriaName)));

                    // Save the result to the repository
                    testResultRepository.save(result);

                } catch (NumberFormatException e) {
                    log.error("Invalid value for " + criteriaNames[j] + ": " + values[j]);
                }
            }
        }

        // Prepare a response string to include in the response map
        String response = String.format(
                "Test Data:\nTest Type: %s\nBattery Capacity: %.2f\nMax Support: %.2f\nEngine Power Max: %.2f\nEngine Power Nominal: %.2f\nEngine Torque: %.2f\n",
                testRequest.getTestType(), testRequest.getBatteryCapacity(), testRequest.getMaxSupport(),
                testRequest.getEnginePowerMax(), testRequest.getEnginePowerNominal(), testRequest.getEngineTorque()
        );

        Bike bike = bikeRepository.findById(bikeIdsave.get().intValue())
                .orElseThrow(() -> new RuntimeException("Bike not found for ID: " + bikeIdsave.get()));

        Customer customer = bike.getCustomer();

        String bikeDetails = String.format(
                "Bike Info:\nBrand: %s\nMotor Type: %s\nDescription: %s\n",
                bike.getBrand(), bike.getMotorType(), bike.getDescription()
        );

        String customerDetails = String.format(
                "Customer Info:\nName: %s %s\nPhone: %s\n",
                customer.getName(), customer.getSurname(), customer.getPhoneNumber()
        );

        // Prepare the response data
        Map<String, Object> responseData = new HashMap<>();
        responseData.put("testReport", response);
        responseData.put("csvData", csvData);  // Include the raw CSV data in the response
        responseData.put("bikeInfo", bikeDetails);
        responseData.put("customerInfo", customerDetails);
        return ResponseEntity.ok(responseData);
    }




    @GetMapping("/get-test-id")
    public ResponseEntity<String> getTestId() {
        String id = testId.get();
        return id != null ? ResponseEntity.ok(id) : ResponseEntity.status(HttpStatus.NOT_FOUND).body("No test ID available.");
    }

    @GetMapping("/test-status")
    public ResponseEntity<Map<String, Object>> checkGmodStatus() {
        HttpHeaders headers = new HttpHeaders();
        headers.set("X-Api-Key", X_KEY);

        String currentTestId = testId.get(); // Get the test ID directly from the AtomicReference
        if (currentTestId == null) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("error", "Test ID is not available."));
        }

        HttpEntity<Void> request = new HttpEntity<>(headers);

        try {
            // Construct the correct API URL with the test ID
            String url = API_URL + "/" + currentTestId;
            ResponseEntity<Map> response = restTemplate.exchange(url, HttpMethod.GET, request, Map.class);
            Map<String, Object> responseBody = response.getBody();
            // Check if JSON contains "completed": true
            boolean isCompleted = responseBody != null &&
                    responseBody.containsKey("state") &&
                    responseBody.get("state") != null &&
                    responseBody.get("state").toString()
                            .equalsIgnoreCase("completed");

            return ResponseEntity.ok(Map.of("completed", isCompleted, "benchId",testData.get().getBenchId()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of("error", "Failed to connect to GMOD: " + e.getMessage()));
        }
    }
}
