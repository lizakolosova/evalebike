package kdg.be.evalebike.service;


import kdg.be.evalebike.domain.ErrorLog;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

public interface ErrorLogService {

Page<ErrorLog> searchErrors(String search, String status, String severity, LocalDateTime startDate, LocalDateTime endDate,
                                       Pageable pageable);

    ErrorLog getErrorById(Integer id);
    ErrorLog resolveError(Integer id, String resolutionNotes);
    Map<String, Long> getErrorCounts();
    List<ErrorLog> getRecentErrors();
    long getTotalErrorCount();
    List<ErrorLog> getAllErrors();
    int getRecentErrorsCount();
}
