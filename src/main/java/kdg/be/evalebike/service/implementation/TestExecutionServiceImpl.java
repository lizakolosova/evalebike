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
import java.time.format.DateTimeFormatter;
import java.util.*;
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
        BikeTestType testType = testTypeRepository.findByTestName(testRequest.testType().toUpperCase())
                .orElseThrow(() -> new RuntimeException("Test type not found"));

        Bike bike = bikeRepository.findById(testRequest.bikeId())
                .orElseThrow(() -> new RuntimeException("Bike not found, ID: " + testRequest.bikeId()));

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

    @Override
    public Map<Integer, Customer> getCustomerMapForTestExecutions(List<BikeTestExecution> testExecutions) {
        Map<Integer, Customer> customerMap = new HashMap<>();
        for (BikeTestExecution testExecution : testExecutions) {
            BikeTestExecution alt = testExecutionRepository.findByIdWithBikeAndCustomer(testExecution.getId());
            if (alt != null && alt.getBike() != null && alt.getBike().getCustomer() != null) {
                customerMap.put(alt.getBike().getId(), alt.getBike().getCustomer());
            }
        }
        return customerMap;
    }

    @Override
    public Map<String, Object> getCustomerTestDetails(BikeTestExecution execution) {
        Map<String, Object> data = new HashMap<>();
        Bike bike = execution.getBike();

        data.put("bikeBrand", bike.getBrand());
        data.put("bikeType", bike.getMotorType());

        String formattedDate = execution.getExecutedAt().format(DateTimeFormatter.ofPattern("dd MMM yyyy"));
        data.put("date", formattedDate);

        // TODO: Replace hardcoded values when test logic is available
        // i can't use the testresultservice here can i...
        data.put("rating", "A");
        Map<String, Boolean> testResults = new LinkedHashMap<>();
        testResults.put("Battery Capacity Test", true);
        testResults.put("Brake Test", false);
        testResults.put("Lighting Test", true);
        testResults.put("Tire Quality Test", true);
        testResults.put("Full Power Test", false);

        data.put("testResults", testResults);
        return data;
    }

    @Override
    public List<Bike> getBikesFromTestExecutions(List<BikeTestExecution> testExecutions) {
        Set<Integer> seenId = new HashSet<>();
        List<Bike> bikes = new ArrayList<>();

        for (BikeTestExecution testExecution : testExecutions) {
            BikeTestExecution full = testExecutionRepository.findByIdWithBikeAndCustomer(testExecution.getId());
            if (full != null && full.getBike() != null && !seenId.contains(full.getBike().getId())) {
                bikes.add(full.getBike());
                seenId.add(full.getBike().getId());
            }
        }

        return bikes;
    }


}