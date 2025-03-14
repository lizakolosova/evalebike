package kdg.be.evalebike.controller.api;

import org.springframework.http.*;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestTemplate;

import java.util.Map;
import java.util.concurrent.atomic.AtomicReference;

@RestController
@RequestMapping("/api")
public class RestApiController {

    private final RestTemplate restTemplate = new RestTemplate();
    private final String API_URL = "https://testbench.raoul.dev/api/test";
    private final String X_KEY = "37bf9b6d-506d-477d-822d-31f794bb297a"; // Replace with actual key

    private final AtomicReference<String> testId = new AtomicReference<>(); // Global variable for storing test ID
    //I'm not sure about the mappings here too
    @PostMapping("/send-done")
    public ResponseEntity<String> sendDoneRequest() {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set("X-Api-Key", X_KEY);

        // Data to be sent in the request body
        Map<String, Object> requestBody = Map.of(
                "type", "STRESS",
                "batteryCapacity", 500,
                "maxSupport", 340,
                "enginePowerMax", 600,
                "enginePowerNominal", 250,
                "engineTorque", 85
        );

        HttpEntity<Map<String, Object>> request = new HttpEntity<>(requestBody, headers);

        try {
            ResponseEntity<Map> response = restTemplate.exchange(API_URL, HttpMethod.POST, request, Map.class);

            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                // Extract ID from JSON response
                String receivedId = (String) response.getBody().get("id");
                testId.set(receivedId); // Store ID in global variable

                return ResponseEntity.ok("Request sent successfully. Test ID: " + receivedId);
            } else {
                return ResponseEntity.status(response.getStatusCode()).body("Failed to send request.");
            }
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Error connecting to GMOD: " + e.getMessage());
        }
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

            System.out.println(url);
            // Check if JSON contains "completed": true
            boolean isCompleted = responseBody != null &&
                    responseBody.containsKey("state") &&
                    responseBody.get("state") != null &&
                    responseBody.get("state").toString()
                            .equalsIgnoreCase("completed");

            return ResponseEntity.ok(Map.of("completed", isCompleted));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of("error", "Failed to connect to GMOD: " + e.getMessage()));
        }
    }
}
