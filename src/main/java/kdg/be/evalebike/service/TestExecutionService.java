package kdg.be.evalebike.service;

import kdg.be.evalebike.domain.BikeTestExecution;
import kdg.be.evalebike.domain.BikeTestResult;
import kdg.be.evalebike.webapi.dto.test.TestRequestDTO;

import java.util.Map;

public interface TestExecutionService {

    BikeTestExecution saveTestExecution(TestRequestDTO testRequest);
    BikeTestResult saveTestResults(BikeTestExecution execution, Map<String, Double> resultValues);

}
