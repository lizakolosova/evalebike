package kdg.be.evalebike.service.implementation;

import jakarta.transaction.Transactional;
import kdg.be.evalebike.domain.*;
import kdg.be.evalebike.repository.*;
import kdg.be.evalebike.service.TestExecutionService;
import kdg.be.evalebike.webapi.dto.test.TestRequestDTO;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.User;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Service
@Transactional
public class TestExecutionServiceImpl implements TestExecutionService {

    private final TechnicianRepository technicianRepository;
    private final BikeTestExecutionRepository testExecutionRepository;
    private final TestResultRepository testResultRepository;
    private final TestCriteriaRepository testCriteriaRepository;
    private final BikeTestTypeRepository testTypeRepository;
    private final BikeRepository bikeRepository;

    public TestExecutionServiceImpl(TechnicianRepository technicianRepository, BikeTestExecutionRepository testExecutionRepository, TestResultRepository testResultRepository, TestCriteriaRepository testCriteriaRepository, BikeTestTypeRepository testTypeRepository, BikeRepository bikeRepository) {
        this.technicianRepository = technicianRepository;
        this.testExecutionRepository = testExecutionRepository;
        this.testResultRepository = testResultRepository;
        this.testCriteriaRepository = testCriteriaRepository;
        this.testTypeRepository = testTypeRepository;
        this.bikeRepository = bikeRepository;
    }

    @Override
    public BikeTestExecution saveTestExecution(TestRequestDTO testRequest) {
        BikeTestType testType = testTypeRepository.findByTestName(testRequest.getTestType().toUpperCase())
                .orElseThrow(() -> new RuntimeException("Test type not found"));

        Bike bike = bikeRepository.findById(testRequest.getBikeId())
                .orElseThrow(() -> new RuntimeException("Bike not found, ID: " + testRequest.getBikeId()));

        BikeTestExecution execution = new BikeTestExecution();
        execution.setTestType(testType);
        execution.setBike(bike);
        execution.setExecutedAt(LocalDateTime.now());
        //using the expected values from testrequestdto(torque etc etc) to determine pass/fail?

        return testExecutionRepository.save(execution);
    }

    @Override
    public BikeTestResult saveTestResults(BikeTestExecution execution, Map<String, Double> resultValues) {
        BikeTestResult result = new BikeTestResult();
        for (Map.Entry<String, Double> entry : resultValues.entrySet()) {
            String criteriaName = entry.getKey();
            Double value = entry.getValue();

            BikeTestCriteria criteria = testCriteriaRepository.findByCriteria(criteriaName)
                    .orElseThrow(() -> new RuntimeException("Criteria not found: " + criteriaName));

            result.setBikeTestExecution(execution);
            result.setBikeTestCriteria(criteria);
            result.setValue(String.valueOf(value));
            testResultRepository.save(result);
        }
        return result;
    }

    @Override
    public List<BikeTestExecution> findExecutions() {
        return testExecutionRepository.findExecutions();
    }

    @Override
    public BikeTestExecution findByIdWithDetails(Integer id) {
        return testExecutionRepository.findByIdWithDetails(id);
    }

    @Override
    public BikeTestExecution getLatestTest() {
        String username = ((User) SecurityContextHolder.getContext().getAuthentication().getPrincipal()).getUsername();
        List<BikeTestExecution> ex = this.findExecutions();
        BikeTestExecution latest = null;
        for (BikeTestExecution exec : ex) {
            if (exec.getBike() != null && exec.getBike().getCustomer().getEmail().equals(username)) {
                if (latest == null || exec.getExecutedAt().isAfter(latest.getExecutedAt())) {
                    latest = exec;
                }
            }
        }
        return latest;
    }

//    public List<BikeTestExecution> getAllExecutionsForTechnician(int technicianId) {
////        Technician technician = technicianRepository.findCustomersByIdWithBikes(technicianId);
////
////        List<Integer> bikeIds = technician.getCustomers().stream()
////                .flatMap(c -> c.getBikes().stream())
////                .map(Bike::getId)
////                .toList();
////
////        return bikeIds.stream()
////                .flatMap(bikeId -> testExecutionRepository.findByBikeIdWithTestType(bikeId).stream())
////                .toList();
//    }
}