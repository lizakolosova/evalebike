package kdg.be.evalebike.webapi.dto.bike;

import jakarta.validation.constraints.NotBlank;
public record BikeUpdateDTO(
        @NotBlank(message = "Brand is required")
        String brand,

        @NotBlank(message = "Motor type is required")
        String motorType,

        @NotBlank(message = "Description is required")
        String description,

        Double batteryCapacity,
        Double maxSupport,
        Double enginePowerMax,
        Double enginePowerNominal,
        Double engineTorque,
        Double vibrMin,
        Double vibrMax
) {}