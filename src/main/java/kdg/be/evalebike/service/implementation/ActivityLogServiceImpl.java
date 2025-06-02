package kdg.be.evalebike.service.implementation;

import jakarta.transaction.Transactional;
import kdg.be.evalebike.domain.ActivityLog;
import kdg.be.evalebike.repository.ActivityLogRepository;
import kdg.be.evalebike.service.ActivityLogService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@Transactional
public class ActivityLogServiceImpl implements ActivityLogService {

    private final ActivityLogRepository activityLogRepository;

    public ActivityLogServiceImpl(ActivityLogRepository activityLogRepository) {
        this.activityLogRepository = activityLogRepository;
    }

    @Override
    public List<ActivityLog> getRecentActivityLogs(){
        return activityLogRepository.findTop5ByOrderByTimestampDesc();
    }

}
