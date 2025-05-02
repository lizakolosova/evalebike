package kdg.be.evalebike.service.implementation;

import kdg.be.evalebike.domain.BikeTestExecution;
import kdg.be.evalebike.service.TestResultService;

import java.util.LinkedHashMap;
import java.util.Map;

public class TestResultServiceImpl implements TestResultService {

    @Override
    public Map<String, Boolean> getPassFail(BikeTestExecution execution) {
        Map<String, Boolean> testResults = new LinkedHashMap<>();
        testResults.put("Battery Capacity Test", true);
        testResults.put("Brake Test", false);
        testResults.put("Lighting Test", true);
        testResults.put("Tire Quality Test", true);
        testResults.put("Full Power Test", false);
        return testResults;
    }

    @Override
    public String getRating(BikeTestExecution execution) {
        return "A";
    }
}
