package kdg.be.evalebike.repository;

import kdg.be.evalebike.domain.ErrorLog;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface ErrorLogRepository extends JpaRepository<ErrorLog, Integer> {

    Page<ErrorLog> findByDescriptionContainingIgnoreCase(String searchTerm, Pageable pageable);
    Page<ErrorLog> findByStatus(String status, Pageable pageable);
    Page<ErrorLog> findBySeverity(String severity, Pageable pageable);

    List<ErrorLog> findTop5ByOrderByErrorDateDesc();

    @Query("SELECT e.status, COUNT(e) FROM ErrorLog e GROUP BY e.status")
    List<Object[]> countByStatus();

    @Query("SELECT e FROM ErrorLog e WHERE " +
            "(:search IS NULL OR LOWER(e.description) LIKE LOWER(CONCAT('%', :search, '%'))) AND " +
            "(:status IS NULL OR e.status = :status) AND " +
            "(:severity IS NULL OR e.severity = :severity) AND " +
            "(:startDate IS NULL OR e.errorDate >= :startDate) AND " +
            "(:endDate IS NULL OR e.errorDate <= :endDate)")
    Page<ErrorLog> searchErrors(
            @Param("search") String search,
            @Param("status") String status,
            @Param("severity") String severity,
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate,
            Pageable pageable);

    @Query("SELECT COUNT(e) FROM ErrorLog e WHERE e.errorDate >= :recentDate")
    int countRecentErrors(@Param("recentDate") LocalDateTime recentDate);

    List<ErrorLog> findAllByOrderByErrorDateDesc();
}