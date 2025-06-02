package kdg.be.evalebike.service;

import kdg.be.evalebike.webapi.dto.test.MinimalTestRequestDTO;
import org.springframework.http.ResponseEntity;

import java.util.Map;

public interface TestService {

    Integer sendDoneRequest(MinimalTestRequestDTO testRequest);
    Map<String, Object> getTechnicianTestResult(Integer id);

    Map<String, Object> getTestReport(Integer testExecutionId);

    Map<String, Object> checkTestStatus(Integer testExecutionId);
}