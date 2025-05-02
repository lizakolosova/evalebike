package kdg.be.evalebike.webapi.dto.bike;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record BikeAddedDTO(
        @NotBlank(message = "Brand is required")
        @Size(max = 100, message = "Brand name must be max 100 characters!")
        String brand,

        @NotBlank(message = "Motor Type is required")
        @Size(max = 50, message = "Motor type must be at most 50 characters!")
        String motorType,

        @NotBlank(message = "Description is required")
        @Size(max = 255, message = "Description must be at most 255 characters!")
        String description,

        Integer customerId,

        @NotNull(message = "Battery capacity is required")
        Double batteryCapacity,  // added field

        @NotNull(message = "Max support is required")
        Double maxSupport,  // added field

        @NotNull(message = "Engine power max is required")
        Double enginePowerMax,  // added field

        @NotNull(message = "Engine power nominal is required")
        Double enginePowerNominal,  // added field

        @NotNull(message = "Engine torque is required")
        Double engineTorque  // added field
) {}
