package kdg.be.evalebike.service;

import kdg.be.evalebike.domain.BikeTestExecution;

import java.util.Map;

public interface TestResultService {

    Map<String, Boolean> getPassFail(BikeTestExecution execution);
    String getRating(BikeTestExecution execution);
}
