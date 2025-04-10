package kdg.be.evalebike.webapi.dto.customer;

import java.time.LocalDate;

public record CustomerPatchDTO(String name,
                               String surname, String email, String phoneNumber
) {
}
