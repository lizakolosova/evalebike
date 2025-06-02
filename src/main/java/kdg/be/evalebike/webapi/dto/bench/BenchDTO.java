package kdg.be.evalebike.webapi.dto.bench;

import jakarta.validation.constraints.NotBlank;

public record BenchDTO(
        Integer id,

        @NotBlank
        boolean isActive,

        @NotBlank
        Integer locationId
){}
