package kdg.be.evalebike.webapi.dto.bench;

import jakarta.validation.constraints.NotNull;

public record AddBenchDTO(
                           @NotNull
                           Integer locationId){
}

