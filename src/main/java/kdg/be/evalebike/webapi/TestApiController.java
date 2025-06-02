package kdg.be.evalebike.webapi;

import kdg.be.evalebike.domain.BikeTestExecution;
import kdg.be.evalebike.exception.NotFoundException;
import kdg.be.evalebike.security.CustomUserDetails;
import kdg.be.evalebike.service.CustomerService;
import kdg.be.evalebike.service.TechnicianService;
import kdg.be.evalebike.service.TestService;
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

    private final TestService testService;
    private final TestExecutionService testExecutionService;
    private final CustomerService customerService;
    private final TechnicianService technicianService;

    public TestApiController(TestService testService, TestExecutionService testExecutionService, CustomerService customerService, TechnicianService technicianService) {
        this.testService = testService;
        this.testExecutionService = testExecutionService;
        this.customerService = customerService;
        this.technicianService = technicianService;
    }

    @GetMapping("/techniciantestresult/{id}")
    public Map<String, Object> getTechnicianTestResult(@PathVariable Integer id) {
        return testService.getTechnicianTestResult(id);
    }

    @PostMapping("/send-done")
    public ResponseEntity<Integer> sendDoneRequest(@RequestBody MinimalTestRequestDTO testR) {
        try {
            Integer savedId = testService.sendDoneRequest(testR);
            return ResponseEntity.ok(savedId);
        } catch (NotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(null);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(null);
        }
    }

    @GetMapping("/test-report/{testExecutionId}")
    public ResponseEntity<Map<String, Object>> getTestReport(@PathVariable Integer testExecutionId) {
        try {
            Map<String, Object> report = testService.getTestReport(testExecutionId);
            return ResponseEntity.ok(report);
        } catch (NotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", e.getMessage()));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/test-status/{testExecutionId}")
    public ResponseEntity<Map<String, Object>> checkTestStatus(@PathVariable Integer testExecutionId) {
        try {
            Map<String, Object> status = testService.checkTestStatus(testExecutionId);
            return ResponseEntity.ok(status);
        } catch (NotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", e.getMessage()));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of("error", e.getMessage()));
        }
    }


    @GetMapping("/tests/{id}/customer/pdf")
    public ResponseEntity<byte[]> exportTestToPdf(@PathVariable Integer id) {

        BikeTestExecution execution = testExecutionService.findByIdWithDetails(id);

        byte[] pdfBytes = customerService.exportTestToPdf(id);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_PDF);
        headers.setContentDispositionFormData("attachment", "test-details.pdf");
        return new ResponseEntity<>(pdfBytes, headers, HttpStatus.OK);
    }

    @GetMapping("/tests/{id}/test/pdf")
    public ResponseEntity<byte[]> exportTechnicianTestToPdf(@PathVariable Integer id) {

        BikeTestExecution execution = testExecutionService.findByIdWithDetails(id);

        if (execution == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Test not found");
        }

        byte[] pdfBytes = technicianService.exportTestToPdf(id);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_PDF);
        headers.setContentDispositionFormData("attachment",
                "technician-test-results-" + id + ".pdf");

        return new ResponseEntity<>(pdfBytes, headers, HttpStatus.OK);
    }

    @PostMapping("/tests/{id}/email")
    public ResponseEntity<String> sendTestPdfByEmail(@PathVariable Integer id) {
        try {
            technicianService.sendTestPdfByEmail(id);
            return ResponseEntity.ok("Email sent successfully!");
        } catch (ResponseStatusException e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Failed to send email: " + e.getMessage());
        }
    }
}
