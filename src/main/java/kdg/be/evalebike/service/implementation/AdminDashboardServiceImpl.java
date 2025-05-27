package kdg.be.evalebike.service.implementation;

import jakarta.transaction.Transactional;
import kdg.be.evalebike.domain.ActivityLog;
import kdg.be.evalebike.domain.Bench;
import kdg.be.evalebike.repository.ActivityLogRepository;
import kdg.be.evalebike.repository.BenchRepository;
import kdg.be.evalebike.repository.ErrorLogRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional
public class AdminDashboardServiceImpl {
    private final BenchRepository benchRepository;
    private final ErrorLogRepository errorLogRepository;
    private final ActivityLogRepository activityLogRepository;

    public AdminDashboardServiceImpl(BenchRepository benchRepository, ErrorLogRepository errorLogRepository, ActivityLogRepository activityLogRepository) {
        this.benchRepository = benchRepository;
        this.errorLogRepository = errorLogRepository;
        this.activityLogRepository = activityLogRepository;
    }

    public int getActiveBenches(){
        return benchRepository.countActiveBenches();
    }

    public int getTotalBenches(){
        return benchRepository.countTotalBenches();
    }

    public List<Bench> searchBenches(Boolean status) {
        return benchRepository.searchByStatus(status);
    }

    public int getRecentErrors(){
        LocalDateTime recentDate = LocalDateTime.now().minusDays(7);
        return errorLogRepository.countRecentErrors(recentDate);
    }

    public List<ActivityLog> getRecentActivityLogs(){
        return activityLogRepository.findTop5ByOrderByTimestampDesc();
    }


    public List<Bench> searchBenchesByAdmin(Long adminId, Boolean status) {
        if (status == null) {
            // Return all benches for this admin (no status filter)
            return benchRepository.findByAdminId(adminId);
        } else {
            // Return benches filtered by both admin ID and status
            return benchRepository.findByAdminIdAndIsActive(adminId, status);
        }
    }
}


