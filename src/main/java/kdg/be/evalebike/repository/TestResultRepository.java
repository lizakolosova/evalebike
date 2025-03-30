package kdg.be.evalebike.repository;

import kdg.be.evalebike.domain.BikeTestExecution;
import kdg.be.evalebike.domain.BikeTestResult;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TestResultRepository extends JpaRepository<BikeTestResult, Integer> {
    List<BikeTestResult> findByBikeTestExecution(BikeTestExecution testExecution);
}
