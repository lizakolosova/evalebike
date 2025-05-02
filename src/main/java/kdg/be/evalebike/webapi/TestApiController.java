package kdg.be.evalebike.webapi;

import kdg.be.evalebike.service.TestApiService;
import kdg.be.evalebike.webapi.dto.test.MinimalTestRequestDTO;
import kdg.be.evalebike.webapi.dto.test.TestRequestDTO;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api")
public class TestApiController {

    private final TestApiService testService;

    public TestApiController(TestApiService testService) {
        this.testService = testService;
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
}
