package kdg.be.evalebike.repository;

import kdg.be.evalebike.domain.ErrorLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;

@Repository
public interface ErrorLogRepository extends JpaRepository<ErrorLog, Integer> {
    @Query("SELECT COUNT(e) FROM ErrorLog e WHERE e.errorDate >= :recentDate")
    int countRecentErrors(@Param("recentDate") LocalDateTime recentDate);
}