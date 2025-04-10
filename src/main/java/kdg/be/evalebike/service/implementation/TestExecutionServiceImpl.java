package kdg.be.evalebike.service.implementation;

import jakarta.transaction.Transactional;
import kdg.be.evalebike.domain.BikeTestCriteria;
import kdg.be.evalebike.domain.BikeTestExecution;
import kdg.be.evalebike.domain.BikeTestResult;
import kdg.be.evalebike.domain.BikeTestType;
import kdg.be.evalebike.repository.BikeTestExecutionRepository;
import kdg.be.evalebike.repository.BikeTestTypeRepository;
import kdg.be.evalebike.repository.TestCriteriaRepository;
import kdg.be.evalebike.repository.TestResultRepository;
import kdg.be.evalebike.service.TestExecutionService;
import kdg.be.evalebike.webapi.dto.test.TestRequestDTO;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
@Transactional
public class TestExecutionServiceImpl implements TestExecutionService {

    private final BikeTestExecutionRepository testExecutionRepository;
    private final TestResultRepository testResultRepository;
    private final TestCriteriaRepository testCriteriaRepository;
    private final BikeTestTypeRepository testTypeRepository;

    public TestExecutionServiceImpl(BikeTestExecutionRepository testExecutionRepository, TestResultRepository testResultRepository, TestCriteriaRepository testCriteriaRepository, BikeTestTypeRepository testTypeRepository) {
        this.testExecutionRepository = testExecutionRepository;
        this.testResultRepository = testResultRepository;
        this.testCriteriaRepository = testCriteriaRepository;
        this.testTypeRepository = testTypeRepository;
    }

    @Override
    public BikeTestExecution saveTestExecution(TestRequestDTO testRequest) {
        BikeTestType testType = testTypeRepository.findByTestName(testRequest.getTestType().toUpperCase())
                .orElseThrow(() -> new RuntimeException("Test type not found"));

        BikeTestExecution execution = new BikeTestExecution();
        execution.setTestType(testType);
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
}