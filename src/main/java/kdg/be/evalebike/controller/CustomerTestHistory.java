package kdg.be.evalebike.controller;

import jakarta.servlet.http.HttpServletRequest;
import kdg.be.evalebike.domain.Bike;
import kdg.be.evalebike.domain.BikeTestExecution;
import kdg.be.evalebike.domain.BikeTestResult;
import kdg.be.evalebike.domain.QRCode;
import kdg.be.evalebike.exception.NotFoundException;
import kdg.be.evalebike.repository.BikeTestExecutionRepository;
import kdg.be.evalebike.repository.QRCodeRepository;
import kdg.be.evalebike.repository.TestCriteriaRepository;
import kdg.be.evalebike.repository.TestResultRepository;
import kdg.be.evalebike.security.CustomUserDetails;
import kdg.be.evalebike.service.TestExecutionService;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.*;

@Controller
@RequestMapping("/customerhistory")
public class CustomerTestHistory {

    private final TestResultRepository testResultRepository;
    private final BikeTestExecutionRepository bikeTestExecutionRepository;
    private final TestCriteriaRepository testCriteriaRepository;

    private final QRCodeRepository qrCodeRepository;

    public CustomerTestHistory(QRCodeRepository codeRepository, TestResultRepository testResultRepository, BikeTestExecutionRepository bikeTestExecutionRepository, TestCriteriaRepository testCriteriaRepository){
        qrCodeRepository=codeRepository;
        this.testResultRepository=testResultRepository;
        this.bikeTestExecutionRepository=bikeTestExecutionRepository;
        this.testCriteriaRepository=testCriteriaRepository;
    }

    @GetMapping("/{token}")
    public String viewCustomerTest(@PathVariable String token, Model model) {
        try {
            Optional<QRCode> historyOpt = qrCodeRepository.findByToken(token);
            if (historyOpt.isEmpty()) {
                model.addAttribute("error", "Test record not found");
                return "redirect:/homepage";
            }

            QRCode qr = historyOpt.get();

            if (qr.getType() == QRCode.QRType.PRIVATE) {
                Authentication auth = SecurityContextHolder.getContext().getAuthentication();

                if (auth == null || !auth.isAuthenticated() || auth.getPrincipal().equals("anonymousUser")) {
                    return "redirect:/login?returnUrl=/customerhistory/" + token;
                }

                CustomUserDetails userDetails = getUserDetails(auth);
                if (userDetails == null) {
                    return "redirect:/login?returnUrl=/customerhistory/" + token;
                }

                Bike bike = qr.getBike();
                if (bike == null || bike.getCustomer() == null) {
                    model.addAttribute("error", "Access denied");
                    return "redirect:/homepage";
                }

                String loggedInEmail = userDetails.getUsername();
                String customerEmail = bike.getCustomer().getEmail();

                if (!loggedInEmail.equalsIgnoreCase(customerEmail)) {
                    model.addAttribute("error", "Access denied");
                    return "redirect:/homepage";
                }
            }

            Bike bike = qr.getBike();
            model.addAttribute("bike", bike);
            model.addAttribute("isPublicView", qr.getType() == QRCode.QRType.PUBLIC);

            // Get all test executions for this bike
            List<BikeTestExecution> testExecutions = bikeTestExecutionRepository.findByBikeWithTestTypeOrderByExecutedAtDesc(bike);

            if (!testExecutions.isEmpty()) {
                // Prepare test history data
                List<Map<String, Object>> testHistory = prepareTestHistoryData(testExecutions);
                model.addAttribute("testHistory", testHistory);

                // Calculate overall health from most recent test
                Map<String, Object> overallHealth = calculateOverallHealth(testExecutions.get(0));
                model.addAttribute("overallHealth", overallHealth);

                // Get key metrics from most recent test
                Map<String, Object> keyMetrics = extractKeyMetrics(testExecutions.get(0));
                model.addAttribute("keyMetrics", keyMetrics);
            }

            return "customer/customerhistory";

        } catch (Exception e) {
            model.addAttribute("error", "An error occurred while loading the test data");
            return "redirect:/";
        }
    }

    private List<Map<String, Object>> prepareTestHistoryData(List<BikeTestExecution> testExecutions) {
        List<Map<String, Object>> historyData = new ArrayList<>();

        for (BikeTestExecution execution : testExecutions) {
            Map<String, Object> testData = new HashMap<>();

            // Basic test info
            testData.put("executionId", execution.getId());
            testData.put("testType", execution.getTestType().getTestName());
            testData.put("timestamp", execution.getExecutedAt()); // Changed from getTimestamp() to getExecutedAt()

            // Get test results
            List<BikeTestResult> results = testResultRepository.findByBikeTestExecutionFetch(execution);
            Map<String, Double> resultMap = new HashMap<>();

            for (BikeTestResult result : results) {
                resultMap.put(result.getBikeTestCriteria().getCriteria(), result.getValue());
            }

            // Calculate health scores
            testData.put("batteryHealth", calculateBatteryHealth(resultMap));
            testData.put("motorPerformance", calculateMotorPerformance(resultMap));
            testData.put("overallScore", calculateOverallScore(resultMap));
            testData.put("deviationScore", calculateDeviation(execution));

            // Prepare key measurements for display
            List<Map<String, String>> keyMeasurements = new ArrayList<>();
            addMeasurementIfExists(keyMeasurements, "Battery Voltage", resultMap.get("batteryVoltage"), "V");
            addMeasurementIfExists(keyMeasurements, "Battery Current", resultMap.get("batteryCurrent"), "A");
            addMeasurementIfExists(keyMeasurements, "Battery Temperature", resultMap.get("batteryTemperatureCelsius"), "°C");
            addMeasurementIfExists(keyMeasurements, "Max Speed", resultMap.get("bikeWheelSpeedKmh"), "km/h");
            addMeasurementIfExists(keyMeasurements, "Engine Power", resultMap.get("enginePowerWatt"), "W");
            addMeasurementIfExists(keyMeasurements, "Crank Torque", resultMap.get("torqueCrankNm"), "Nm");

            testData.put("keyMeasurements", keyMeasurements);

            // Prepare technical details (more detailed measurements)
            List<Map<String, String>> technicalDetails = new ArrayList<>();
            addMeasurementIfExists(technicalDetails, "Battery Capacity", resultMap.get("batteryCapacity"), "Ah");
            addMeasurementIfExists(technicalDetails, "Engine RPM", resultMap.get("engineRpm"), "rpm");
            addMeasurementIfExists(technicalDetails, "Wheel Power", resultMap.get("wheelPowerWatt"), "W");
            addMeasurementIfExists(technicalDetails, "Cadence", resultMap.get("cadanceRpm"), "rpm");
            addMeasurementIfExists(technicalDetails, "Load Cell Force", resultMap.get("loadcellN"), "N");
            addMeasurementIfExists(technicalDetails, "Horizontal Incline", resultMap.get("horizontalInclination"), "°");
            addMeasurementIfExists(technicalDetails, "Vertical Incline", resultMap.get("verticalInclination"), "°");
            addMeasurementIfExists(technicalDetails, "Load Power", resultMap.get("loadPower"), "W");

            testData.put("technicalDetails", technicalDetails);

            // Add recommendations based on test results
            testData.put("recommendations", generateRecommendations(resultMap, calculateDeviation(execution)));

            historyData.add(testData);
        }

        return historyData;
    }

    private void addMeasurementIfExists(List<Map<String, String>> measurements, String name, Double value, String unit) {
        if (value != null) {
            Map<String, String> measurement = new HashMap<>();
            measurement.put("name", name);
            measurement.put("value", String.format("%.1f", value));
            measurement.put("unit", unit != null ? unit : "");
            measurements.add(measurement);
        }
    }

    private Integer calculateBatteryHealth(Map<String, Double> results) {
        Double voltage = results.get("batteryVoltage");
        Double temperature = results.get("batteryTemperatureCelsius");
        Double capacity = results.get("batteryCapacity");

        if (voltage == null) return null;

        int score = 100;

        // Voltage assessment (assuming 48V system)
        if (voltage < 44.0) score -= 30;
        else if (voltage < 46.0) score -= 15;
        else if (voltage < 47.0) score -= 5;

        // Temperature assessment
        if (temperature != null) {
            if (temperature > 45.0 || temperature < 0.0) score -= 20;
            else if (temperature > 35.0 || temperature < 5.0) score -= 10;
        }

        // Capacity assessment (if available)
        if (capacity != null && capacity < 10.0) {
            score -= 25;
        }

        return Math.max(0, Math.min(100, score));
    }

    private Integer calculateMotorPerformance(Map<String, Double> results) {
        Double enginePower = results.get("enginePowerWatt");
        Double engineRpm = results.get("engineRpm");
        Double wheelPower = results.get("wheelPowerWatt");

        if (enginePower == null) return null;

        int score = 100;

        // Power output assessment
        if (enginePower < 500) score -= 20;
        else if (enginePower < 650) score -= 10;
        else if (enginePower < 700) score -= 5;

        // RPM assessment
        if (engineRpm != null) {
            if (engineRpm > 4000 || engineRpm < 1000) score -= 15;
            else if (engineRpm > 3500 || engineRpm < 1500) score -= 5;
        }

        // Efficiency assessment (if both powers available)
        if (wheelPower != null && enginePower > 0) {
            double efficiency = (wheelPower / enginePower) * 100;
            if (efficiency < 70) score -= 20;
            else if (efficiency < 80) score -= 10;
        }

        return Math.max(0, Math.min(100, score));
    }

    private Integer calculateOverallScore(Map<String, Double> results) {
        Integer batteryHealth = calculateBatteryHealth(results);
        Integer motorPerformance = calculateMotorPerformance(results);

        if (batteryHealth == null && motorPerformance == null) return null;

        if (batteryHealth == null) return motorPerformance;
        if (motorPerformance == null) return batteryHealth;

        return (batteryHealth + motorPerformance) / 2;
    }

    private Map<String, Object> calculateOverallHealth(BikeTestExecution mostRecentTest) {
        Map<String, Object> health = new HashMap<>();

        List<BikeTestResult> results = testResultRepository.findByBikeTestExecutionFetch(mostRecentTest);
        Map<String, Double> resultMap = new HashMap<>();

        for (BikeTestResult result : results) {
            resultMap.put(result.getBikeTestCriteria().getCriteria(), result.getValue());
        }

        Integer batteryScore = calculateBatteryHealth(resultMap);
        Integer overallScore = calculateOverallScore(resultMap);
        double deviationScore = calculateDeviation(mostRecentTest);

        // Determine grade based on overall score
        String grade = "F";
        if (overallScore != null) {
            if (overallScore >= 90) grade = "A";
            else if (overallScore >= 80) grade = "B";
            else if (overallScore >= 70) grade = "C";
            else if (overallScore >= 60) grade = "D";
        }

        health.put("grade", grade);
        health.put("batteryScore", batteryScore != null ? batteryScore : 0);
        health.put("deviationScore", deviationScore);

        return health;
    }

    private Map<String, Object> extractKeyMetrics(BikeTestExecution mostRecentTest) {
        Map<String, Object> metrics = new HashMap<>();

        List<BikeTestResult> results = testResultRepository.findByBikeTestExecutionFetch(mostRecentTest);

        for (BikeTestResult result : results) {
            String criteria = result.getBikeTestCriteria().getCriteria();
            Double value = result.getValue();

            switch (criteria) {
                case "batteryVoltage":
                    metrics.put("batteryVoltage", String.format("%.1f", value));
                    break;
                case "enginePowerWatt":
                    metrics.put("enginePower", String.format("%.0f", value));
                    break;
                case "bikeWheelSpeedKmh":
                    metrics.put("maxSpeed", String.format("%.0f", value));
                    break;
                case "batteryTemperatureCelsius":
                    metrics.put("batteryTemp", String.format("%.1f", value));
                    break;
            }
        }

        return metrics;
    }

    private List<String> generateRecommendations(Map<String, Double> results, double deviationScore) {
        List<String> recommendations = new ArrayList<>();

        Double voltage = results.get("batteryVoltage");
        Double temperature = results.get("batteryTemperatureCelsius");
        Double enginePower = results.get("enginePowerWatt");

        if (voltage != null && voltage < 46.0) {
            recommendations.add("Battery voltage is low - consider charging or battery maintenance");
        }

        if (temperature != null && temperature > 35.0) {
            recommendations.add("Battery temperature is high - allow cooling time between rides");
        }

        if (enginePower != null && enginePower < 600) {
            recommendations.add("Motor performance seems reduced - schedule a motor inspection");
        }

        if (deviationScore > 3.0) {
            recommendations.add("Unusual vibration detected - check wheel alignment and bearing condition");
        }

        if (recommendations.isEmpty()) {
            recommendations.add("All systems performing within normal parameters - keep up the regular maintenance!");
        }

        return recommendations;
    }


    public double calculateDeviation(BikeTestExecution testExecution){
        List<BikeTestResult> horizontal = testResultRepository.findByExecutionAndCriteriaFetch(testExecution,
                testCriteriaRepository.findByCriteria("horizontalInclination")
                        .orElseThrow(() -> new NotFoundException("horizontalInclination criteria not found")));

        List<BikeTestResult> vertical = testResultRepository.findByExecutionAndCriteriaFetch(testExecution,
                testCriteriaRepository.findByCriteria("verticalInclination")
                        .orElseThrow(() -> new NotFoundException("verticalInclination criteria not found")));


        Bike bike = testExecution.getBike();

        double maxHorizontal = horizontal.stream()
                .mapToDouble(BikeTestResult::getValue)
                .max().orElse(0);


        double minHorizontal = horizontal.stream()
                .mapToDouble(BikeTestResult::getValue)
                .min().orElse(0);

        double maxVertical = vertical.stream()
                .mapToDouble(BikeTestResult::getValue)
                .max().orElse(0);

        double minVertical = vertical.stream()
                .mapToDouble(BikeTestResult::getValue)
                .min().orElse(0);


        double healthyRange = bike.getVibrMax() - bike.getVibrMin();

        double deviationHorizontal = (maxHorizontal - minHorizontal) / healthyRange;
        double deviationVertical = (maxVertical - minVertical) / healthyRange;

        return (deviationHorizontal + deviationVertical) / 2.0;
    }

    public static CustomUserDetails getUserDetails(Authentication auth) {
        if (auth != null && auth.getPrincipal() instanceof CustomUserDetails) {
            return (CustomUserDetails) auth.getPrincipal();
        }
        return null;
    }



}
