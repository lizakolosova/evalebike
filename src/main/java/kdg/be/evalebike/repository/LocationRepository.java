package kdg.be.evalebike.repository;

import kdg.be.evalebike.domain.Location;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface LocationRepository extends JpaRepository<Location, Integer> {
    List<Location> findByAdminId(int adminId);
    void deleteByAdminId(int adminId);
}
