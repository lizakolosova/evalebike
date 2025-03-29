package kdg.be.evalebike.repository;

import kdg.be.evalebike.domain.Bench;
import kdg.be.evalebike.domain.BikeTestResult;
import kdg.be.evalebike.domain.Location;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface BenchRepository extends JpaRepository<Bench, Long> {

    @Query("SELECT COUNT(b) FROM Bench b WHERE b.isActive = true ")
    int countActiveBenches();

    @Query("SELECT COUNT(b) FROM Bench b")
    int countTotalBenches();

    @Query("SELECT b FROM Bench b " +
            "WHERE (:status IS NULL OR b.isActive = :status)")
    List<Bench> searchByStatus(@Param("status") Boolean status);

    @Query("SELECT b FROM Bench b WHERE b.isActive = false ORDER BY b.id ASC")
    List<Bench> findAvailableBench();

}
