package kdg.be.evalebike.service;

import kdg.be.evalebike.domain.BikeTestExecution;
import kdg.be.evalebike.domain.BikeTestResult;

import java.util.List;
import java.util.Map;

public interface TestResultService {

    Map<String, Boolean> getPassFail(BikeTestExecution execution);
    String getRating(BikeTestExecution execution);
    List<BikeTestResult> findResultsByExecutionAndCriteria(BikeTestExecution execution, String criteriaName);
}
