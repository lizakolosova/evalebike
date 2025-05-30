package kdg.be.evalebike.webapi.dto.location;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record AddLocationDTO(
        @NotBlank(message = "Shop name is required")
        @Size(min = 2, max = 50, message = "Shop name must be between 5 and 50 characters")
        String shopName,

        @NotBlank(message = "Address is required")
        @Size(min = 5, max = 50, message = "Address must be between 5 and 50 character")
        String address,

        @NotBlank(message = "Zipcode is required")
        @Size(min = 3, max = 10, message = "Zipcode must be between 3 and 10 characters")
        String zipcode,

        @NotBlank(message = "City is required")
        @Size(min = 1, max = 40, message = "City must be between 1 and 40 characters")
        String city,

        int adminId) {
}
