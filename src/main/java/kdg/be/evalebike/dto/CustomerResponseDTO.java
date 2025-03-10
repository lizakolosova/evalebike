package kdg.be.evalebike.dto;

import java.time.LocalDate;

public record CustomerResponseDTO(
        Integer id,
        String name,
        String surname,
        String email,
        String phoneNumber,
        LocalDate createdDate
) {
}


//Includes id to let the client know what was created.
//Ensures data integrity when sending back to clients.