package kdg.be.evalebike.service;

import kdg.be.evalebike.domain.Bike;
import kdg.be.evalebike.domain.BikeTestExecution;
import kdg.be.evalebike.domain.BikeTestType;
import kdg.be.evalebike.domain.Customer;
import kdg.be.evalebike.webapi.dto.test.TestRequestDTO;

import java.util.List;
import java.util.Map;

public interface TestExecutionService {

    BikeTestExecution saveTestExecution(TestRequestDTO testRequest);
    List<BikeTestExecution> findExecutions();
    BikeTestExecution findByIdWithDetails(Integer id);
    public BikeTestExecution getLatestTest(String email);
    Map<Integer, Customer> getCustomerMapForTestExecutions(List<BikeTestExecution> testExecutions);
    Map<String, Object> getCustomerTestDetails(BikeTestExecution execution);
    List<Bike> getBikesFromTestExecutions(List<BikeTestExecution> testExecutions);
    List<BikeTestExecution> getAllExecutionsForLocation(int technicianId, String brand, String type);
    BikeTestExecution getLatestTestForTechnician(int technicianId);
    Map<String, Map<String, Double>> findResultsAndCalculateStats(Integer id);
    List<BikeTestExecution> getAllExecutionsForAdmin(int adminId, String brand, String type);

    BikeTestType getTestTypeByName(String testTypeName);
}
