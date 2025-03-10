package kdg.be.evalebike.dto;

import java.time.LocalDate;

public record TechnicianAddedDTO(
        Integer id,
        String name,
        String surname,
        String email,
        String phoneNumber,
        LocalDate createdDate,
        Integer adminId
) {
}
