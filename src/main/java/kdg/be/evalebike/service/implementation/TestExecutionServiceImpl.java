package kdg.be.evalebike.service.implementation;

import jakarta.persistence.EntityNotFoundException;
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

    private final BikeTestExecutionRepository testExecutionRepository;
    private final BikeTestTypeRepository testTypeRepository;
    private final BikeRepository bikeRepository;
    private final TechnicianRepository technicianRepository;
    private final  CustomerRepository customerRepository;
    private final TestResultRepository testResultRepository;
    private final TestCriteriaRepository testCriteriaRepository;

    public TestExecutionServiceImpl(BikeTestExecutionRepository testExecutionRepository, BikeTestTypeRepository testTypeRepository, BikeRepository bikeRepository, TechnicianRepository technicianRepository, CustomerRepository customerRepository, TestResultRepository testResultRepository, TestCriteriaRepository testCriteriaRepository) {
        this.testExecutionRepository = testExecutionRepository;
        this.testTypeRepository = testTypeRepository;
        this.bikeRepository = bikeRepository;
        this.technicianRepository = technicianRepository;
        this.customerRepository = customerRepository;
        this.testResultRepository = testResultRepository;
        this.testCriteriaRepository = testCriteriaRepository;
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
    public BikeTestExecution getLatestTestForTechnician(int technicianId) {
        return testExecutionRepository.findFirstByBike_Customer_Technician_IdOrderByExecutedAtDesc(technicianId);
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

        List<BikeTestResult> enginePowerWattResults = testResultRepository.findByExecutionAndCriteriaFetch(execution, testCriteriaRepository.findByCriteria("enginePowerWatt").get());
        List<BikeTestResult> rollTorqueResults = testResultRepository.findByExecutionAndCriteriaFetch(execution, testCriteriaRepository.findByCriteria("rollTorque").get());
        List<BikeTestResult> wheelPowerResults = testResultRepository.findByExecutionAndCriteriaFetch(execution, testCriteriaRepository.findByCriteria("wheelPowerWatt").get());

        //max value per criteria
        double maxEnginePowerWatt = enginePowerWattResults.stream()
                .mapToDouble(result -> parseDouble(result.getValue()))
                .max()
                .orElse(0);

        double maxRollTorque = rollTorqueResults.stream()
                .mapToDouble(result -> parseDouble(result.getValue()))
                .max()
                .orElse(0);

        double maxWheelPower = wheelPowerResults.stream()
                .mapToDouble(result -> parseDouble(result.getValue()))
                .max()
                .orElse(0);

        double expectedEnginePower = bike.getEnginePowerMax();
        double expectedTorque = bike.getEngineTorque();
        double expectedSupport = bike.getMaxSupport();

        // Deviations
        double enginePowerDeviation = expectedEnginePower > 0 ? Math.abs((maxEnginePowerWatt - expectedEnginePower) / expectedEnginePower) * 100 : 100;
        double torqueDeviation = expectedTorque > 0 ? Math.abs((maxRollTorque - expectedTorque) / expectedTorque) * 100 : 100;
        double supportDeviation = expectedSupport > 0 ? Math.abs((maxWheelPower - expectedSupport) / expectedSupport) * 100 : 100;
        double avgDeviation = (enginePowerDeviation + torqueDeviation + supportDeviation) / 3;




        // Calculate Battery Test Details
        List<BikeTestResult> batteryVoltageResults = testResultRepository.findByExecutionAndCriteriaFetch(execution, testCriteriaRepository.findByCriteria("batteryVoltage").get());
        List<BikeTestResult> batteryCurrentResults = testResultRepository.findByExecutionAndCriteriaFetch(execution, testCriteriaRepository.findByCriteria("batteryCurrent").get());

        if (!batteryVoltageResults.isEmpty() && !batteryCurrentResults.isEmpty()) {
            double totalCapacity = 0.0;
            double totalTime = 0.0;


            // Calculate available battery capacity using voltage and current data
            for (int i = 1; i < batteryVoltageResults.size(); i++) {
                BikeTestResult prevVoltage = batteryVoltageResults.get(i - 1);
                BikeTestResult currentVoltage = batteryVoltageResults.get(i);
                BikeTestResult currentCurrent = batteryCurrentResults.get(i);

                // Time difference in milliseconds
                long prevTimestamp = prevVoltage.getTimestamp().getTime(); // Convert to milliseconds
                long currentTimestamp = currentVoltage.getTimestamp().getTime(); // Convert to milliseconds
                long timeDifferenceMillis = currentTimestamp - prevTimestamp;

                // Convert time difference to hours
                double timeIntervalHours = timeDifferenceMillis / 1000.0 / 3600.0;

                // Calculate energy (Wh) for the time interval
                double energy = parseDouble(currentVoltage.getValue()) * parseDouble(currentCurrent.getValue()) * timeIntervalHours;
                totalCapacity += energy;
                totalTime += timeIntervalHours;
            }


            // Expected battery capacity from bike's specs
            double expectedCapacity = bike.getBatteryCapacity(); // in Wh

            // calc battery health
            double batteryHealth = (totalCapacity / expectedCapacity) * 100;

            // round battery
            int batteryHealthScore = (int) Math.round(batteryHealth);

            // Calculate rating
            double finalS = (batteryHealthScore * 0.5) + ((100 - avgDeviation) * 0.5);//50%-50%
            String rating = calculateRatingFromCombinedScore(finalS);
            data.put("rating", rating);
            data.put("batteryScore", batteryHealthScore);
            data.put("deviationScore", (int) Math.round(100 - avgDeviation));
            Map<String, Boolean> testResults = new LinkedHashMap<>();
            Map<String, Integer> values = bike.getInspectionResults();
            testResults.put("Battery Capacity Test", batteryHealthScore>80);
            testResults.put("Power Test", avgDeviation<=10);
            if(values!=null){
                testResults.put("Lighting Test",  values.containsKey("lightning") && (values.get("lightning") == 3 || values.get("lightning") == 4));
                testResults.put("Brake Test",  values.containsKey("brake") && (values.get("brake") == 3 || values.get("brake") == 4));
                testResults.put("Tire Quality Test", values.containsKey("tireQuality") && (values.get("tireQuality") == 3 || values.get("tireQuality") == 4));
            }

            data.put("testResults", testResults);
            //i know, this logic should be in a different class(testresultservice), but for now ill keep here becaus i want tomaintainmy sanit y
        }

        return data;
    }

    private String calculateRatingFromCombinedScore(double score) {
        if (score >= 95) return "A+";
        if (score >= 85) return "A";
        if (score >= 70) return "B";
        if (score >= 55) return "C";
        if (score >= 40) return "D";
        return "F";
    }

    private double parseDouble(String value) {
        try {
            return Double.parseDouble(value);
        } catch (NumberFormatException e) {
            return 0;  // Return 0 if the value cannot be parsed
        }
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


}