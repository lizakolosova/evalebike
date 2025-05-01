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
import java.util.stream.Collectors;

@Service
@Transactional
public class TestExecutionServiceImpl implements TestExecutionService {

    private final TechnicianRepository technicianRepository;
    private final BikeTestExecutionRepository testExecutionRepository;
    private final TestResultRepository testResultRepository;
    private final TestCriteriaRepository testCriteriaRepository;
    private final BikeTestTypeRepository testTypeRepository;
    private final BikeRepository bikeRepository;
    private final LocationRepository locationRepository;
    private final CustomerRepository customerRepository;

    public TestExecutionServiceImpl(TechnicianRepository technicianRepository, BikeTestExecutionRepository testExecutionRepository, TestResultRepository testResultRepository, TestCriteriaRepository testCriteriaRepository, BikeTestTypeRepository testTypeRepository, BikeRepository bikeRepository, LocationRepository locationRepository, CustomerRepository customerRepository) {
        this.technicianRepository = technicianRepository;
        this.testExecutionRepository = testExecutionRepository;
        this.testResultRepository = testResultRepository;
        this.testCriteriaRepository = testCriteriaRepository;
        this.testTypeRepository = testTypeRepository;
        this.bikeRepository = bikeRepository;
        this.locationRepository = locationRepository;
        this.customerRepository = customerRepository;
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

    public List<BikeTestExecution> getAllExecutionsForLocation(int technicianId) {
        Technician technician = technicianRepository.findById(technicianId).orElseThrow(() -> new RuntimeException("Technician not found"));
        Integer locationId = technician.getLocation().getId();
        Location location = locationRepository.findByIdWithTechnicians(locationId);
        List<Customer> customers = customerRepository.findByTechnicianIdWithBikes(technicianId);

        List<Integer> bikeIds = customers.stream()
                .flatMap(c -> c.getBikes().stream())
                .map(Bike::getId)
                .toList();

        return bikeIds.stream()
                .flatMap(bikeId -> testExecutionRepository.findByBikeIdWithTestType(bikeId).stream())
                .toList();
    }

    @Override
    public Map<String, Double> findResultsAndCalculateAvg(Integer id) {
        return testExecutionRepository.findByIdWithTestResults(id).getTestResults().stream()
                .collect(Collectors.groupingBy(
                        tr -> tr.getBikeTestCriteria().getCriteria(),
                        Collectors.averagingDouble(tr -> Double.parseDouble(tr.getValue()))

                ));
    }

    public List<BikeTestResult> getTestResultsForExecution(Integer executionId) {
        BikeTestExecution execution = testExecutionRepository.findByIdWithTestResults(executionId);
        return execution.getTestResults();
    }

}