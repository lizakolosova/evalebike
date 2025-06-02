package kdg.be.evalebike.service;

import kdg.be.evalebike.webapi.dto.test.MinimalTestRequestDTO;
import org.springframework.http.ResponseEntity;

import java.util.Map;

public interface TestService {

    ResponseEntity<Integer> sendDoneRequest(MinimalTestRequestDTO testRequest);
    Map<String, Object> getTechnicianTestResult(Integer id);

    ResponseEntity<Map<String, Object>> getTestReport(Integer testExecutionId);

    ResponseEntity<Map<String, Object>> checkTestStatus(Integer testExecutionId);
}