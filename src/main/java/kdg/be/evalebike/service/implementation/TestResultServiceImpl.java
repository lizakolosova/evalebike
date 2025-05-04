package kdg.be.evalebike.service.implementation;

import jakarta.transaction.Transactional;
import kdg.be.evalebike.domain.BikeTestExecution;
import kdg.be.evalebike.domain.BikeTestResult;
import kdg.be.evalebike.service.TestResultService;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@Transactional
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
    public List<BikeTestResult> findResultsByExecutionAndCriteria(BikeTestExecution execution, String criteriaName) {
        return execution.getTestResults().stream()
                .filter(r -> r.getBikeTestCriteria().getCriteria().equals(criteriaName))
                .sorted(Comparator.comparing(BikeTestResult::getTimestamp))
                .collect(Collectors.toList());
    }


    @Override
    public String getRating(BikeTestExecution execution) {
        return "A";
    }
}
