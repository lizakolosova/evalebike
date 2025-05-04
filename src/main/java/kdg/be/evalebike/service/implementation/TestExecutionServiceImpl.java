package kdg.be.evalebike.service.implementation;

import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import kdg.be.evalebike.domain.*;
import kdg.be.evalebike.repository.*;
import kdg.be.evalebike.service.TestExecutionService;
import kdg.be.evalebike.webapi.dto.test.TestRequestDTO;
import kdg.be.evalebike.webapi.dto.test.TestResultDTO;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.User;
import org.springframework.stereotype.Service;

import java.awt.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class TestExecutionServiceImpl implements TestExecutionService {

    private final BikeTestExecutionRepository testExecutionRepository;
    private final BikeTestTypeRepository testTypeRepository;
    private final BikeRepository bikeRepository;
    private final CustomerRepository customerRepository;
    private final TechnicianRepository technicianRepository;
    private final LocationRepository locationRepository;

    public TestExecutionServiceImpl(BikeTestExecutionRepository testExecutionRepository, BikeTestTypeRepository testTypeRepository, BikeRepository bikeRepository, CustomerRepository customerRepository, TechnicianRepository technicianRepository, LocationRepository locationRepository) {
        this.testExecutionRepository = testExecutionRepository;
        this.testTypeRepository = testTypeRepository;
        this.bikeRepository = bikeRepository;
        this.customerRepository = customerRepository;
        this.technicianRepository = technicianRepository;
        this.locationRepository = locationRepository;
    }

    @Override
    public BikeTestExecution saveTestExecution(TestRequestDTO testRequest) {
        BikeTestType testType = testTypeRepository.findByTestName(testRequest.getTestType().toUpperCase())
                .orElseThrow(() -> new RuntimeException("Test type not found"));

        Bike bike = bikeRepository.findById(testRequest.getBikeId().intValue())
                .orElseThrow(() -> new RuntimeException("Bike not found, ID: " + testRequest.getBikeId()));

        BikeTestExecution execution = new BikeTestExecution();
        execution.setTestType(testType);
        execution.setBike(bike);
        execution.setExecutedAt(LocalDateTime.now());
        //using the expected values from testrequestdto(torque etc etc) to determine pass/fail?

        return testExecutionRepository.save(execution);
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

    @Override
    public List<BikeTestExecution> getAllExecutionsForLocation(int technicianId, String brand, String type) {
        if (brand != null && brand.isBlank()) brand = null;
        if (type != null && type.isBlank()) type = null;

        String finalBrand = (brand != null) ? brand.trim() : null;
        String finalType = (type != null) ? type.trim() : null;

        int locationId = technicianRepository.findById(technicianId)
                .orElseThrow(() -> new EntityNotFoundException("Technician not found"))
                .getLocation()
                .getId();

        List<Customer> customers = customerRepository.findByLocationIdWithBikes(locationId);

        List<Integer> filteredBikeIds = customers.stream()
                .flatMap(c -> c.getBikes().stream())
                .filter(bike ->
                        (finalBrand == null || (bike.getBrand() != null && bike.getBrand().trim().equalsIgnoreCase(finalBrand))) &&
                                (finalType == null || (bike.getMotorType() != null && bike.getMotorType().trim().equalsIgnoreCase(finalType)))
                )
                .map(Bike::getId)
                .toList();

        return filteredBikeIds.stream()
                .flatMap(bikeId -> testExecutionRepository.findByBikeIdWithTestType(bikeId).stream())
                .toList();
    }

    @Override
    public Map<String, Object> findResultsAndCalculateAvg(Integer id) {
        return testExecutionRepository.findByIdWithTestResults(id).getTestResults().stream()
                .collect(Collectors.groupingBy(
                        tr -> tr.getBikeTestCriteria().getCriteria(),
                        Collectors.collectingAndThen(Collectors.toList(), list -> {
                            try {
                                list.forEach(result -> Double.parseDouble(result.getValue()));
                                return list.stream()
                                        .map(result -> Double.parseDouble(result.getValue()))
                                        .collect(Collectors.averagingDouble(Double::doubleValue));
                            } catch (NumberFormatException e) {
                                return list.get(list.size() - 1).getValue();
                            }
                        })
                ));
    }


    @Override
    public Map<String, List<TestResultDTO>> getTimeSeriesPoints(BikeTestExecution execution) {
        return execution.getTestResults().stream()
                .filter(result -> isNumeric(result.getValue()))
                .collect(Collectors.groupingBy(
                        result -> result.getBikeTestCriteria().getCriteria(),
                        Collectors.mapping(
                                result -> new TestResultDTO(result.getTimestamp().toString(), Double.parseDouble(result.getValue())),
                                Collectors.toList()
                        )
                ));
    }

    private boolean isNumeric(String value) {
        try {
            Double.parseDouble(value);
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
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

    @Override
    public BikeTestExecution getExecutionWithResults(int id) {
        return testExecutionRepository.findByIdWithTestResults(id);
    }

}