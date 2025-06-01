package kdg.be.evalebike.repository;

import kdg.be.evalebike.domain.BikeComponentStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface BikeComponentStatusRepository extends JpaRepository<BikeComponentStatus, Integer> {
}
