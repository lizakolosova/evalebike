package kdg.be.evalebike.service.implementation;

import jakarta.transaction.Transactional;
import kdg.be.evalebike.domain.BikeTestCriteria;
import kdg.be.evalebike.repository.TestCriteriaRepository;
import kdg.be.evalebike.service.TestCriteriaService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@Transactional
public class TestCriteriaServiceImpl implements TestCriteriaService {
     private final TestCriteriaRepository testCriteriaRepository;
     public TestCriteriaServiceImpl(TestCriteriaRepository testCriteriaRepository) {
         this.testCriteriaRepository = testCriteriaRepository;
     }

    @Override
    public List<BikeTestCriteria> getAll(){
         return testCriteriaRepository.findAll();
    }

}
