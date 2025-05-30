package kdg.be.evalebike.repository;

import kdg.be.evalebike.domain.BikeFunctionalCheck;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface BikeFunctionalCheckRepository extends JpaRepository<BikeFunctionalCheck, Integer>  {
}
