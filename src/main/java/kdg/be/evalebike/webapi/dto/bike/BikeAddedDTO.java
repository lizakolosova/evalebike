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
        @Size(max = 255, message = "Description must be at most 255 characters1")
        String description,

        @NotNull(message = "Customer ID is required")
        Integer customerId
) {
}
