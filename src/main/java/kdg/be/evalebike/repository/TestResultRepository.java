package kdg.be.evalebike.repository;

import kdg.be.evalebike.domain.BikeTestCriteria;
import kdg.be.evalebike.domain.BikeTestExecution;
import kdg.be.evalebike.domain.BikeTestResult;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TestResultRepository extends JpaRepository<BikeTestResult, Integer> {
    List<BikeTestResult> findByBikeTestExecution(BikeTestExecution testExecution);
    @Query("SELECT br FROM BikeTestResult br " +
            "JOIN FETCH br.bikeTestCriteria btc " +  // Force-load criteria
            "WHERE br.bikeTestExecution = :testExecution")
    List<BikeTestResult> findByBikeTestExecutionFetch(@Param("testExecution") BikeTestExecution testExecution);
    @Query("SELECT br FROM BikeTestResult br " +
            "JOIN FETCH br.bikeTestCriteria btc " +
            "WHERE br.bikeTestExecution = :testExecution AND br.bikeTestCriteria = :criteria")
    List<BikeTestResult> findByExecutionAndCriteriaFetch(@Param("testExecution") BikeTestExecution testExecution,
                                                         @Param("criteria") BikeTestCriteria criteria);

}
