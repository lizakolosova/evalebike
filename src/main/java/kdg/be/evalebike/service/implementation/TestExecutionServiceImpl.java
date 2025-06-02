package kdg.be.evalebike.service.implementation;

import jakarta.transaction.Transactional;
import kdg.be.evalebike.domain.*;
import kdg.be.evalebike.exception.NotFoundException;
import kdg.be.evalebike.repository.*;
import kdg.be.evalebike.service.TestExecutionService;
import kdg.be.evalebike.webapi.dto.test.TestRequestDTO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Service
@Transactional
public class TestExecutionServiceImpl implements TestExecutionService {

    private static final Logger logger = LoggerFactory.getLogger(TestExecutionServiceImpl.class);

    private final BikeTestExecutionRepository testExecutionRepository;
    private final BikeTestTypeRepository testTypeRepository;
    private final BikeRepository bikeRepository;
    private final CustomerRepository customerRepository;
    private final TestResultRepository testResultRepository;
    private final TestCriteriaRepository testCriteriaRepository;
    private final CustomerTechnicianRepository customerTechnicianRepository;
    private final LocationRepository locationRepository;

    public TestExecutionServiceImpl(BikeTestExecutionRepository testExecutionRepository, BikeTestTypeRepository testTypeRepository, BikeRepository bikeRepository, CustomerRepository customerRepository, TestResultRepository testResultRepository, TestCriteriaRepository testCriteriaRepository, CustomerTechnicianRepository customerTechnicianRepository, LocationRepository locationRepository) {
        this.testExecutionRepository = testExecutionRepository;
        this.testTypeRepository = testTypeRepository;
        this.bikeRepository = bikeRepository;
        this.customerRepository = customerRepository;
        this.testResultRepository = testResultRepository;
        this.testCriteriaRepository = testCriteriaRepository;
        this.customerTechnicianRepository = customerTechnicianRepository;
        this.locationRepository = locationRepository;
    }

    @Override
    public BikeTestExecution saveTestExecution(TestRequestDTO testRequest) {
        logger.info("Saving test execution for bikeId: {}", testRequest.getBikeId());
        BikeTestType testType = testTypeRepository.findByTestName(testRequest.getTestType().toUpperCase())
                .orElseThrow(() -> new NotFoundException("Test type not found"));
        Bike bike = bikeRepository.findById(testRequest.getBikeId())
                .orElseThrow(() -> new NotFoundException("Bike not found, ID: " + testRequest.getBikeId()));

        BikeTestExecution execution = new BikeTestExecution();
        execution.setTestType(testType);
        execution.setBike(bike);
        execution.setExecutedAt(LocalDateTime.now());

        return testExecutionRepository.save(execution);
    }

    @Override
    public List<BikeTestExecution> findExecutions() {
        logger.info("Fetching all test executions");
        return testExecutionRepository.findExecutions();
    }

    @Override
    public BikeTestExecution findByIdWithDetails(Integer id) {
        logger.info("Fetching test execution with details for id: {}", id);
        BikeTestExecution execution = testExecutionRepository.findByIdWithDetails(id);
        if (execution == null) {
            throw new NotFoundException("Test execution not found for id: " + id);
        }
        return execution;
    }

    @Override
    public BikeTestExecution getLatestTest(String email) {
        logger.info("Fetching latest test execution for user: {}", email);
        return findExecutions().stream()
                .filter(exec -> exec.getBike() != null
                        && exec.getBike().getCustomer() != null
                        && exec.getBike().getCustomer().getEmail().equals(email))
                .max(Comparator.comparing(BikeTestExecution::getExecutedAt))
                .orElse(null);
    }

    @Override
    public BikeTestExecution getLatestTestForTechnician(int technicianId) {
        logger.info("Fetching latest test execution for technicianId: {}", technicianId);

        return testExecutionRepository.findFirstByBike_Customer_CustomerTechnicians_Technician_IdOrderByExecutedAtDesc(technicianId);
    }


    @Override
    public Map<Integer, Customer> getCustomerMapForTestExecutions(List<BikeTestExecution> testExecutions) {
        logger.info("Building customer map for test executions");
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
        logger.info("Calculating test details for execution id: {}", execution.getId());
        Map<String, Object> data = new HashMap<>();
        Bike bike = execution.getBike();

        data.put("bikeBrand", bike.getBrand());
        data.put("bikeType", bike.getMotorType());

        String formattedDate = execution.getExecutedAt().format(DateTimeFormatter.ofPattern("dd MMM yyyy"));
        data.put("date", formattedDate);

        List<BikeTestResult> enginePowerWattResults = testResultRepository.findByExecutionAndCriteriaFetch(execution,
                testCriteriaRepository.findByCriteria("enginePowerWatt")
                        .orElseThrow(() -> new NotFoundException("enginePowerWatt criteria not found")));
        List<BikeTestResult> rollTorqueResults = testResultRepository.findByExecutionAndCriteriaFetch(execution,
                testCriteriaRepository.findByCriteria("rollTorque")
                        .orElseThrow(() -> new NotFoundException("rollTorque criteria not found")));
        List<BikeTestResult> wheelPowerResults = testResultRepository.findByExecutionAndCriteriaFetch(execution,
                testCriteriaRepository.findByCriteria("wheelPowerWatt")
                        .orElseThrow(() -> new NotFoundException("wheelPowerWatt criteria not found")));

        double maxEnginePowerWatt = enginePowerWattResults.stream()
                .mapToDouble(BikeTestResult::getValue)
                .max().orElse(0);

        double maxRollTorque = rollTorqueResults.stream()
                .mapToDouble(BikeTestResult::getValue)
                .max().orElse(0);

        double maxWheelPower = wheelPowerResults.stream()
                .mapToDouble(BikeTestResult::getValue)
                .max().orElse(0);

        // PUT THIS IN TESTEXECUTIONSERVICE, AND THEN PUT IT ONTO TestApiServiceImpl.java
        double expectedEnginePower = bike.getEnginePowerMax();
        double expectedTorque = bike.getEngineTorque();
        double expectedSupport = bike.getMaxSupport();

        double enginePowerDeviation = expectedEnginePower > 0 ? Math.abs((maxEnginePowerWatt - expectedEnginePower) / expectedEnginePower) * 100 : 100;
        double torqueDeviation = expectedTorque > 0 ? Math.abs((maxRollTorque - expectedTorque) / expectedTorque) * 100 : 100;
        double supportDeviation = expectedSupport > 0 ? Math.abs((maxWheelPower - expectedSupport) / expectedSupport) * 100 : 100;
        double avgDeviation = (enginePowerDeviation + torqueDeviation + supportDeviation) / 3;

        List<BikeTestResult> batteryVoltageResults = testResultRepository.findByExecutionAndCriteriaFetch(execution,
                testCriteriaRepository.findByCriteria("batteryVoltage")
                        .orElseThrow(() -> new NotFoundException("batteryVoltage criteria not found")));
        List<BikeTestResult> batteryCurrentResults = testResultRepository.findByExecutionAndCriteriaFetch(execution,
                testCriteriaRepository.findByCriteria("batteryCurrent")
                        .orElseThrow(() -> new NotFoundException("batteryCurrent criteria not found")));

        if (!batteryVoltageResults.isEmpty() && !batteryCurrentResults.isEmpty()) {
            int batteryHealthScore = getBatteryHealthScore(batteryVoltageResults, batteryCurrentResults, bike);
            double finalS = (batteryHealthScore * 0.5) + ((100 - avgDeviation) * 0.5);
            String rating = calculateRatingFromCombinedScore(finalS);
            data.put("rating", rating);
            data.put("batteryScore", batteryHealthScore);
            data.put("deviationScore", (int) Math.round(100 - avgDeviation));
            Map<String, Boolean> testResults = getStringBooleanMap(bike, batteryHealthScore, avgDeviation);
            data.put("testResults", testResults);
        }

        return data;
    }

    private static Map<String, Boolean> getStringBooleanMap(Bike bike, int batteryHealthScore, double avgDeviation) {
        Map<String, Boolean> testResults = new LinkedHashMap<>();
        Map<String, Integer> values = bike.getInspectionResults();
        testResults.put("Battery Capacity Test", batteryHealthScore > 80);
        testResults.put("Power Test", avgDeviation <= 10);
        if (values != null) {
            testResults.put("Lighting Test", values.containsKey("lightning") && (values.get("lightning") == 3 || values.get("lightning") == 4));
            testResults.put("Brake Test", values.containsKey("brake") && (values.get("brake") == 3 || values.get("brake") == 4));
            testResults.put("Tire Quality Test", values.containsKey("tireQuality") && (values.get("tireQuality") == 3 || values.get("tireQuality") == 4));
        }
        return testResults;
    }

    private static int getBatteryHealthScore(List<BikeTestResult> batteryVoltageResults, List<BikeTestResult> batteryCurrentResults, Bike bike) {
        double totalCapacity = 0.0;
        for (int i = 1; i < batteryVoltageResults.size(); i++) {
            double energy = getEnergy(batteryVoltageResults, batteryCurrentResults, i);
            totalCapacity += energy;
        }

        Double expectedCapacityDouble = bike.getBatteryCapacity();

        if (expectedCapacityDouble == null || expectedCapacityDouble <= 0) {
            return 0;
        }

        // Now it's safe to unbox to a primitive double
        double expectedCapacity = expectedCapacityDouble; // Auto-unboxing is safe here
        double batteryHealth = (totalCapacity / expectedCapacity) * 100;
        return (int) Math.round(batteryHealth);
    }

    private static double getEnergy(List<BikeTestResult> batteryVoltageResults, List<BikeTestResult> batteryCurrentResults, int i) {
        BikeTestResult prevVoltage = batteryVoltageResults.get(i - 1);
        BikeTestResult currentVoltage = batteryVoltageResults.get(i);
        BikeTestResult currentCurrent = batteryCurrentResults.get(i);

        long prevTimestamp = prevVoltage.getTimestamp().getTime();
        long currentTimestamp = currentVoltage.getTimestamp().getTime();
        double timeIntervalHours = (currentTimestamp - prevTimestamp) / 1000.0 / 3600.0;

        return currentVoltage.getValue() * currentCurrent.getValue() * timeIntervalHours;
    }

    private String calculateRatingFromCombinedScore(double score) {
        if (score >= 95) return "A+";
        if (score >= 85) return "A";
        if (score >= 70) return "B";
        if (score >= 55) return "C";
        if (score >= 40) return "D";
        return "F";
    }

    @Override
    public List<Bike> getBikesFromTestExecutions(List<BikeTestExecution> testExecutions) {
        logger.info("Getting bikes from test executions");
        Set<Integer> seenId = new HashSet<>();
        List<Bike> bikes = new ArrayList<>();
        for (BikeTestExecution testExecution : testExecutions) {
            BikeTestExecution full = testExecutionRepository.findByIdWithBikeAndCustomer(testExecution.getId());
            if (full != null && full.getBike() != null && seenId.add(full.getBike().getId())) {
                bikes.add(full.getBike());
            }
        }
        return bikes;
    }

    @Override
    public Map<String, Map<String, Double>> findResultsAndCalculateStats(Integer id) {
        logger.info("Calculating statistics for execution id: {}", id);
        BikeTestExecution execution = testExecutionRepository.findByIdWithTestResults(id);
        if (execution == null) {
            throw new NotFoundException("Test execution not found for id: " + id);
        }
        return execution.getTestResults().stream()
                .collect(Collectors.groupingBy(
                        tr -> tr.getBikeTestCriteria().getCriteria(),
                        Collectors.collectingAndThen(Collectors.toList(), this::calculateStats)
                ));
    }

    private Map<String, Double> calculateStats(List<BikeTestResult> results) {
        List<Double> values = results.stream()
                .map(BikeTestResult::getValue)
                .collect(Collectors.toList());
        double avg = calculateAverage(values);
        double stddev = calculateStdDev(values, avg);
        double min = values.stream().mapToDouble(Double::doubleValue).min().orElse(0.0);
        double max = values.stream().mapToDouble(Double::doubleValue).max().orElse(0.0);

        Map<String, Double> stats = new HashMap<>();
        stats.put("average", avg);
        stats.put("stddev", stddev);
        stats.put("min", min);
        stats.put("max", max);
        return stats;
    }


    private double calculateAverage(List<Double> values) {
        return values.stream().mapToDouble(Double::doubleValue).average().orElse(0.0);
    }

    private double calculateStdDev(List<Double> values, double avg) {
        if (values.size() <= 1) return 0.0;
        double variance = values.stream()
                .mapToDouble(v -> Math.pow(v - avg, 2))
                .sum() / values.size();
        return Math.sqrt(variance);
    }

    @Override
    public List<BikeTestExecution> getAllExecutionsForLocation(int technicianId, String brand, String type) {
        if (brand != null && brand.isBlank()) brand = null;
        if (type != null && type.isBlank()) type = null;

        List<Integer> customerIds = customerTechnicianRepository.findCustomerIdsByTechnicianId(technicianId);

        List<Customer> customers = customerRepository.findByIdInWithBikes(customerIds);

        String finalBrand = brand;
        String finalType = type;
        List<Integer> filteredBikeIds = customers.stream()
                .flatMap(c -> c.getBikes().stream())
                .filter(bike ->
                        (finalBrand == null || (bike.getBrand() != null && bike.getBrand().trim().equalsIgnoreCase(finalBrand.trim()))) &&
                                (finalType == null || (bike.getMotorType() != null && bike.getMotorType().trim().equalsIgnoreCase(finalType.trim())))
                )
                .map(Bike::getId)
                .toList();

        return filteredBikeIds.stream()
                .flatMap(bikeId -> testExecutionRepository.findByBikeIdWithTestType(bikeId).stream())
                .toList();
    }

    @Override
    public List<BikeTestExecution> getAllExecutionsForAdmin(int adminId, String brand, String type) {
        if (brand != null && brand.isBlank()) brand = null;
        if (type != null && type.isBlank()) type = null;

        List<Location> locations = locationRepository.findByAdminId(adminId);
        logger.info("Locations: {}", locations);

        List<Technician> technicians = locations.stream()
                .map(Location::getTechnician)
                .filter(Objects::nonNull)
                .toList();
        logger.info("Technicians: {}", technicians);

        List<Integer> technicianIds = technicians.stream().map(Technician::getId).toList();
        List<Integer> customerIds = customerTechnicianRepository.findCustomerIdsByTechnicianIds(technicianIds);
        logger.info("Customer IDs: {}", customerIds);

        List<Customer> customers = customerRepository.findByIdInWithBikes(customerIds);
        logger.info("Customers: {}", customers);

        String finalBrand = brand;
        String finalType = type;
        List<Integer> filteredBikeIds = customers.stream()
                .flatMap(c -> c.getBikes().stream())
                .filter(bike ->
                        (finalBrand == null || (bike.getBrand() != null && bike.getBrand().trim().equalsIgnoreCase(finalBrand.trim()))) &&
                                (finalType == null || (bike.getMotorType() != null && bike.getMotorType().trim().equalsIgnoreCase(finalType.trim())))
                )
                .map(Bike::getId)
                .toList();
        logger.info("Filtered Bike IDs: {}", filteredBikeIds);

        List<BikeTestExecution> executions = filteredBikeIds.stream()
                .flatMap(bikeId -> testExecutionRepository.findByBikeIdWithTestType(bikeId).stream())
                .toList();
        logger.info("Executions found: {}", executions.size());

        return executions;
    }

    @Override
    public BikeTestType getTestTypeByName(String testTypeName) {
        return testTypeRepository.findByTestName(testTypeName.toUpperCase())
                .orElseThrow(() -> new NotFoundException("BikeTestType not found with name: " + testTypeName));
    }

}
