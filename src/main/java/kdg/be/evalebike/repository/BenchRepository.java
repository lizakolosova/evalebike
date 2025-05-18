package kdg.be.evalebike.repository;

import kdg.be.evalebike.domain.Bench;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface BenchRepository extends JpaRepository<Bench, Integer> {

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
