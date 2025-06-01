package kdg.be.evalebike.webapi.dto.bike;

import java.util.Map;

public record BikeResponseDTO(
        Integer id,
        String brand,
        String motorType,
        String description,
        Integer customerId,
        Double batteryCapacity,
        Double maxSupport,
        Double enginePowerMax,
        Double enginePowerNominal,
        Double engineTorque,
        Double vibrMin,
        Double vibrMax,
        Map<String, Integer> inspectionResults
) {}
