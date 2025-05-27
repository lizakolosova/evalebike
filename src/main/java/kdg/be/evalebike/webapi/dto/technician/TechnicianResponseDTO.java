package kdg.be.evalebike.webapi.dto.technician;

import java.time.LocalDate;

public record TechnicianResponseDTO(
        Integer id,
        String name,
        String surname,
        String email,
        String phoneNumber,
        LocalDate createdDate,
        Integer adminId
) {
}