package kdg.be.evalebike.webapi.dto.bike;

import java.util.Map;

import kdg.be.evalebike.domain.BikeComponent;
import kdg.be.evalebike.domain.FunctionalStatus;

public record FunctionalCheckRequestDTO(
        Integer bikeId,
        Map<BikeComponent, FunctionalStatus> componentStatuses
) {}

