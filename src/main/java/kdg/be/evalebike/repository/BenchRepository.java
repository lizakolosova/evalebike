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

    @Query("SELECT b FROM Bench b WHERE b.location.admin.id = :adminId")
    List<Bench> findByAdminId(@Param("adminId") Long adminId);

    @Query("SELECT b FROM Bench b WHERE b.location.admin.id = :adminId AND b.isActive = :status")
    List<Bench> findByAdminIdAndIsActive(@Param("adminId") Long adminId, @Param("status") boolean status);


}
