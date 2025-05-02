package kdg.be.evalebike.webapi.dto.bike;

import org.antlr.v4.runtime.misc.NotNull;

public record BikeResponseDTO(
        Integer id,
        String brand,
        String motorType,
        String description,
        Integer customerId,
        Double batteryCapacity,  // added field
        Double maxSupport,  // added field
        Double enginePowerMax,  // added field
        Double enginePowerNominal,  // added field
        Double engineTorque  // added field
) {}
