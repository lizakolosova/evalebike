package kdg.be.evalebike.service.implementation;

import kdg.be.evalebike.domain.ErrorLog;
import kdg.be.evalebike.repository.ErrorLogRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class ErrorLogServiceImpl {

    private final ErrorLogRepository errorLogRepository;

    public ErrorLogServiceImpl(ErrorLogRepository errorLogRepository) {
        this.errorLogRepository = errorLogRepository;
    }

    public Page<ErrorLog> searchErrors(String search, String status, String severity,
                                       LocalDateTime startDate, LocalDateTime endDate,
                                       Pageable pageable) {
        return errorLogRepository.searchErrors(search, status, severity, startDate, endDate, pageable);
    }

    public ErrorLog getErrorById(Integer id) {
        return errorLogRepository.findById(id).orElseThrow(() ->
                new RuntimeException("Error log not found with id: " + id));
    }

    public ErrorLog resolveError(Integer id, String resolutionNotes) {
        ErrorLog error = getErrorById(id);
        error.setStatus("RESOLVED");
        error.setResolutionNotes(resolutionNotes);
        return errorLogRepository.save(error);
    }

    public Map<String, Long> getErrorCounts() {
        Map<String, Long> counts = new HashMap<>();
        errorLogRepository.countByStatus().forEach(obj ->
                counts.put((String) obj[0], (Long) obj[1]));
        return counts;
    }

    public List<ErrorLog> getRecentErrors() {
        return errorLogRepository.findTop5ByOrderByErrorDateDesc();
    }

    public long getTotalErrorCount() {
        return errorLogRepository.count();
    }

    public List<ErrorLog> getAllErrors() {
        return errorLogRepository.findAllByOrderByErrorDateDesc();
    }

}
