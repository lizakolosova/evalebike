package kdg.be.evalebike.webapi.dto.bike;

import org.antlr.v4.runtime.misc.NotNull;

public record BikeResponseDTO (


        Integer id,
        String brand,
        String motorType,
        String description,
        Integer customerId

){}