package kdg.be.evalebike.service;

import kdg.be.evalebike.domain.Bike;
import kdg.be.evalebike.domain.BikeTestExecution;
import kdg.be.evalebike.domain.BikeTestResult;
import kdg.be.evalebike.domain.Customer;
import kdg.be.evalebike.webapi.dto.test.TestRequestDTO;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Map;

public interface TestExecutionService {

    BikeTestExecution saveTestExecution(TestRequestDTO testRequest);
    BikeTestResult saveTestResults(BikeTestExecution execution, Map<String, Double> resultValues);

    List<BikeTestExecution> findExecutions();
    BikeTestExecution findByIdWithDetails(Integer id);

    BikeTestExecution getLatestTest();
    List<BikeTestExecution> getAllExecutionsForLocation(int technicianId);
    Map<String, Double> findResultsAndCalculateAvg(Integer id);
    List<BikeTestResult> getTestResultsForExecution(Integer executionId);
    Map<Integer, Customer> getCustomerMapForTestExecutions(List<BikeTestExecution> testExecutions);
    Map<String, Object> getCustomerTestDetails(BikeTestExecution execution);
    List<Bike> getBikesFromTestExecutions(List<BikeTestExecution> testExecutions);
}
