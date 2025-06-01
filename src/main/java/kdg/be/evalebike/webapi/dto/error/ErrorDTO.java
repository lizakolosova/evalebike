package kdg.be.evalebike.webapi.dto.error;


import kdg.be.evalebike.domain.ErrorLog;

import java.time.LocalDateTime;

public record ErrorDTO(
        Integer id,
        String message,
        String status,
        String severity,
        LocalDateTime errorDate,
        String resolutionNotes
) {
    public static ErrorDTO from(ErrorLog error) {
        return new ErrorDTO(
                error.getId(),
                error.getDescription(),
                error.getStatus(),
                error.getSeverity(),
                error.getErrorDate(),
                error.getResolutionNotes());
    }
}