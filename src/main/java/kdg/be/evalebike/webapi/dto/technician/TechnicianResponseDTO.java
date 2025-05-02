package kdg.be.evalebike.webapi.dto.technician;

import java.time.LocalDate;

public record TechnicianResponseDTO(
        Integer id,
        String name,
        String surname,
        String email,
        String phoneNumber,
        LocalDate createdDate,
        Integer adminId // ✅ Added to match the mapper
) {
}



//For security reasons, We do NOT return the password in the API response.