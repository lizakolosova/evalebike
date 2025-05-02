package kdg.be.evalebike.webapi.dto.bike;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record BikeResponseDTO (
        @Positive
        Integer id,

        @NotBlank
        String brand,

        @NotBlank
        String motorType,

        @Size(max = 500)
        String description,

        @Positive
        Integer customerId
) {}
