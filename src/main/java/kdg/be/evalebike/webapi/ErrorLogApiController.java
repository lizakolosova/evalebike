package kdg.be.evalebike.webapi;

import kdg.be.evalebike.domain.ErrorLog;
import kdg.be.evalebike.service.implementation.ErrorLogServiceImpl;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.Map;

@RestController
@RequestMapping("/api/admins/errors")
public class ErrorLogApiController {
    private final ErrorLogServiceImpl errorLogServiceImpl;

    public ErrorLogApiController(ErrorLogServiceImpl errorLogServiceImpl) {
        this.errorLogServiceImpl = errorLogServiceImpl;
    }

    @GetMapping
    public Page<ErrorLog> getErrors(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String severity,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate,
            @PageableDefault(size = 10) Pageable pageable) {
        return errorLogServiceImpl.searchErrors(search, status, severity, startDate, endDate, pageable);
    }

    @PostMapping("/{id}/resolve")
    public ResponseEntity<?> resolveError(
            @PathVariable Integer id,
            @RequestBody(required = false) Map<String, String> requestBody) {
        try {
            String resolutionNotes = requestBody != null ? requestBody.get("resolutionNotes") : null;
            ErrorLog resolvedError = errorLogServiceImpl.resolveError(id, resolutionNotes);
            return ResponseEntity.ok(resolvedError);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("message", e.getMessage()));
        }
    }
    @GetMapping("/{id}")
    public ErrorLog getError(@PathVariable Integer id) {
        return errorLogServiceImpl.getErrorById(id);
    }

    @GetMapping("/counts")
    public Map<String, Long> getErrorCounts() {
        return errorLogServiceImpl.getErrorCounts();
    }

    @GetMapping("/recent")
    public Iterable<ErrorLog> getRecentErrors() {
        return errorLogServiceImpl.getRecentErrors();
    }
}
