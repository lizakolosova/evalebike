package kdg.be.evalebike.webapi.dto.bike;

import jakarta.validation.constraints.*;

public record BikeResponseDTO(
        @Positive
        Integer id,

        @NotBlank
        String brand,

        @NotBlank
        String motorType,

        @Size(max = 500)
        String description,

        @Positive
        Integer customerId,

        @Positive
        Double batteryCapacity,

        @Positive
        Double maxSupport,

        @Positive
        Double enginePowerMax,

        @Positive
        Double enginePowerNominal,

        @Positive
        Double engineTorque
) {}
