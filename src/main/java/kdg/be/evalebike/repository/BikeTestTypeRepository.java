package kdg.be.evalebike.repository;

import kdg.be.evalebike.domain.BikeTestType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface BikeTestTypeRepository extends JpaRepository<BikeTestType, Integer> {

    Optional<BikeTestType> findByTestName(String name);

}
