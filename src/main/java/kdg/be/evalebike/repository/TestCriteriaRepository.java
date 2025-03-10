package kdg.be.evalebike.repository;

import kdg.be.evalebike.domain.BikeTestCriteria;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface TestCriteriaRepository extends JpaRepository<BikeTestCriteria, Integer> {
}