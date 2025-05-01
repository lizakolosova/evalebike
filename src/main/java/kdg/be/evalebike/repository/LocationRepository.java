package kdg.be.evalebike.repository;

import kdg.be.evalebike.domain.Location;
import kdg.be.evalebike.domain.Technician;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface LocationRepository extends JpaRepository<Location, Integer> {

    @Query("""
    SELECT l
    FROM Location l
    JOIN FETCH l.technicians t
    WHERE l.id = :id
""")
    Location findByIdWithTechnicians(@Param("id") Integer id);



}
