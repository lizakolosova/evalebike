package kdg.be.evalebike.service;

import kdg.be.evalebike.domain.ActivityLog;

import java.util.List;

public interface ActivityLogService {
    public List<ActivityLog> getRecentActivityLogs();
}
