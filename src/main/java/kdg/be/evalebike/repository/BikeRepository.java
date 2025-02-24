package kdg.be.evalebike.repository;

import kdg.be.evalebike.domain.Bike;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BikeRepository extends JpaRepository<Bike, Integer> {
}
