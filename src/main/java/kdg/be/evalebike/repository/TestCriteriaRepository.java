package kdg.be.evalebike.repository;

import kdg.be.evalebike.domain.BikeTestCriteria;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface TestCriteriaRepository extends JpaRepository<BikeTestCriteria, Integer> {

    Optional<BikeTestCriteria> findByCriteria(String cr);

}