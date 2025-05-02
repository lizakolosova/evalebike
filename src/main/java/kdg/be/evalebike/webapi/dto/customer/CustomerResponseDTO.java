package kdg.be.evalebike.webapi.dto.customer;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public record CustomerResponseDTO(
        Integer id,

        @NotBlank
        String name,

        @NotBlank
        String surname,

        @Email
        String email,

        @NotBlank
        String phoneNumber,

        @NotNull
        LocalDate createdDate,

        Integer technicianId
)
{}
