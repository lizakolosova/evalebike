package kdg.be.evalebike.service.implementation;

import kdg.be.evalebike.domain.ActivityLog;
import kdg.be.evalebike.domain.Bench;
import kdg.be.evalebike.repository.ActivityLogRepository;
import kdg.be.evalebike.repository.BenchRepository;
import kdg.be.evalebike.repository.ErrorLogRepository;
import kdg.be.evalebike.webapi.BenchDTO;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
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
}


