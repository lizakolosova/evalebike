package kdg.be.evalebike.webapi.dto.customer;

import java.time.LocalDate;

public record CustomerResponseDTO(
        Integer id,
        String name,
        String surname,
        String email,
        String phoneNumber,
        LocalDate createdDate,
        Integer technicianId // ✅ Added to response DTO
) {
}



//Includes id to let the client know what was created.
//Ensures data integrity when sending back to clients.