package kdg.be.evalebike.repository;

import kdg.be.evalebike.domain.Location;
import kdg.be.evalebike.domain.Technician;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface LocationRepository extends JpaRepository<Location, Integer> {

    @Query("""
    SELECT t.id FROM Location l
    JOIN l.technician t
    WHERE l.id = :locationId
""")
    List<Integer> findTechnicianIdsByLocationId(Integer locationId);

}
