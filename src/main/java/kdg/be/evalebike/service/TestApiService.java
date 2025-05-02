package kdg.be.evalebike.service;

import kdg.be.evalebike.webapi.dto.test.MinimalTestRequestDTO;
import kdg.be.evalebike.webapi.dto.test.TestRequestDTO;
import org.springframework.http.ResponseEntity;

import java.util.Map;

public interface TestApiService {
    ResponseEntity<String> sendDoneRequest(MinimalTestRequestDTO testRequest);

    Map<String, Object> getTechnicianTestResult(Integer id);

    ResponseEntity<Map<String, Object>> getTestReport();

    ResponseEntity<String> getTestId();

    ResponseEntity<Map<String, Object>> checkTestStatus();

    Map<String, Object> getTestCsv();
}
