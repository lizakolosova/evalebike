package kdg.be.evalebike.webapi.dto.bike;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.Map;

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
        Double batteryCapacity,

        @NotNull(message = "Max support is required")
        Double maxSupport,

        @NotNull(message = "Engine power max is required")
        Double enginePowerMax,

        @NotNull(message = "Engine power nominal is required")
        Double enginePowerNominal,

        @NotNull(message = "Engine torque is required")
        Double engineTorque,

        @NotNull(message = "Min Vibration is required")
        Double vibrMin,

        @NotNull(message = "Max Vibration is required")
        Double vibrMax,

        Map<String, Integer> inspectionResults
) {}
