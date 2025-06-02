package kdg.be.evalebike.repository;

import kdg.be.evalebike.domain.BikeFunctionalCheck;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.awt.print.Pageable;
import java.util.List;

@Repository
public interface BikeFunctionalCheckRepository extends JpaRepository<BikeFunctionalCheck, Integer>  {
    @Query("""
    SELECT c FROM BikeFunctionalCheck c
    LEFT JOIN FETCH c.componentStatuses
    LEFT JOIN FETCH c.bike
    WHERE c.bike.id = :bikeId
      AND c.checkDate = (
        SELECT MAX(c2.checkDate)
        FROM BikeFunctionalCheck c2
        WHERE c2.bike.id = :bikeId
      )
""")
    BikeFunctionalCheck findLatestCheckWithComponentStatuses(@Param("bikeId") Integer bikeId);


}
