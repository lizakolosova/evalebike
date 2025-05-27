package kdg.be.evalebike.webapi;

import kdg.be.evalebike.domain.BikeTestExecution;
import kdg.be.evalebike.security.CustomUserDetails;
import kdg.be.evalebike.service.CustomerService;
import kdg.be.evalebike.service.TestApiService;
import kdg.be.evalebike.service.TestExecutionService;
import kdg.be.evalebike.webapi.dto.test.MinimalTestRequestDTO;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.Map;

@RestController
@RequestMapping("/api")
public class TestApiController {

    private final TestApiService testService;
    private final TestExecutionService testExecutionService;
    private final CustomerService customerService;

    public TestApiController(TestApiService testService, TestExecutionService testExecutionService, CustomerService customerService) {
        this.testService = testService;
        this.testExecutionService = testExecutionService;
        this.customerService = customerService;
    }

    @PostMapping("/send-done")
    public ResponseEntity<String> sendDoneRequest(@RequestBody MinimalTestRequestDTO testRequest) {
        return testService.sendDoneRequest(testRequest);
    }

    @GetMapping("/techniciantestresult/{id}")
    public Map<String, Object> getTechnicianTestResult(@PathVariable Integer id) {
        return testService.getTechnicianTestResult(id);
    }

    @GetMapping("/test-report")
    public ResponseEntity<Map<String, Object>> getTestReport() {
        return testService.getTestReport();
    }

    @GetMapping("/get-test-id")
    public ResponseEntity<String> getTestId() {
        return testService.getTestId();
    }

    @GetMapping("/test-status")
    public ResponseEntity<Map<String, Object>> checkStatus() {
        return testService.checkTestStatus();
    }

    @GetMapping("/tests/{id}/pdf")
    public ResponseEntity<byte[]> exportTestToPdf(@PathVariable Integer id,
                                                  @AuthenticationPrincipal CustomUserDetails userDetails) {

        BikeTestExecution execution = testExecutionService.findByIdWithDetails(id);

        if (execution == null || !execution.getBike().getCustomer().getEmail().equals(userDetails.getUsername())) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
        }

        byte[] pdfBytes = customerService.exportTestToPdf(id);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_PDF);
        headers.setContentDispositionFormData("attachment", "test-details.pdf");
        return new ResponseEntity<>(pdfBytes, headers, HttpStatus.OK);
    }

    @PostMapping("/tests/{id}/email")
    public ResponseEntity<String> sendTestPdfByEmail(@PathVariable Integer id,
                                                     @AuthenticationPrincipal CustomUserDetails userDetails) {
        try {
            customerService.sendTestPdfByEmail(id, userDetails.getUsername());
            return ResponseEntity.ok("Email sent successfully!");
        } catch (ResponseStatusException e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Failed to send email: " + e.getMessage());
        }
    }
}
