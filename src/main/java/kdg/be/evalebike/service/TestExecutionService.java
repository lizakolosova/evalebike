package kdg.be.evalebike.service;

import kdg.be.evalebike.domain.Bike;
import kdg.be.evalebike.domain.BikeTestExecution;
import kdg.be.evalebike.domain.BikeTestResult;
import kdg.be.evalebike.domain.Customer;
import kdg.be.evalebike.webapi.dto.test.TestRequestDTO;
import kdg.be.evalebike.webapi.dto.test.TestResultDTO;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Map;

public interface TestExecutionService {

    BikeTestExecution saveTestExecution(TestRequestDTO testRequest);
    List<BikeTestExecution> findExecutions();
    BikeTestExecution findByIdWithDetails(Integer id);
    BikeTestExecution getLatestTest();
    List<BikeTestExecution> getAllExecutionsForLocation(int technicianId, String brand, String type);
    Map<String, Object> findResultsAndCalculateAvg(Integer id);
    Map<Integer, Customer> getCustomerMapForTestExecutions(List<BikeTestExecution> testExecutions);
    Map<String, Object> getCustomerTestDetails(BikeTestExecution execution);
    List<Bike> getBikesFromTestExecutions(List<BikeTestExecution> testExecutions);
    Map<String, List<TestResultDTO>> getTimeSeriesPoints(BikeTestExecution execution);
    BikeTestExecution getExecutionWithResults(int id);
}
