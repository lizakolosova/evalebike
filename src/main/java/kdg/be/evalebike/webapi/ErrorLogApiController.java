package kdg.be.evalebike.webapi;

import kdg.be.evalebike.domain.ErrorLog;
import kdg.be.evalebike.service.implementation.ErrorLogServiceImpl;
import kdg.be.evalebike.webapi.dto.error.ErrorDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admins/errors")
public class ErrorLogApiController {
    private final ErrorLogServiceImpl errorLogServiceImpl;

    public ErrorLogApiController(ErrorLogServiceImpl errorLogServiceImpl) {
        this.errorLogServiceImpl = errorLogServiceImpl;
    }

    @GetMapping
    public Page<ErrorDTO> getErrors(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String severity,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate,
            @PageableDefault(size = 10) Pageable pageable) {
        return errorLogServiceImpl.searchErrors(search, status, severity, startDate, endDate, pageable)
                .map(ErrorDTO::from);
    }

    @PostMapping("/{id}/resolve")
    public ResponseEntity<?> resolveError(
            @PathVariable Integer id,
            @RequestBody(required = false) Map<String, String> requestBody) {
        try {
            String resolutionNotes = requestBody != null ? requestBody.get("resolutionNotes") : null;
            ErrorLog resolvedError = errorLogServiceImpl.resolveError(id, resolutionNotes);
            return ResponseEntity.ok(ErrorDTO.from(resolvedError));
        } catch (Exception e) {
            System.err.println("OOAAAAAAAAAAAAAAAAAAAA : " + e.getMessage() + " / / / ");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("message", e.getMessage()));
        }
    }
    @GetMapping("/{id}")
    public ErrorDTO getError(@PathVariable Integer id) {
        return ErrorDTO.from(errorLogServiceImpl.getErrorById(id));
    }

    @GetMapping("/counts")
    public Map<String, Long> getErrorCounts() {
        return errorLogServiceImpl.getErrorCounts();
    }

    @GetMapping("/recent")
    public List<ErrorDTO> getRecentErrors() {
        return errorLogServiceImpl.getRecentErrors()
                .stream()
                .map(ErrorDTO::from)
                .toList();
    }

}
