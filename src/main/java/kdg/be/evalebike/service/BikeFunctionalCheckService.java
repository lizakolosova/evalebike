package kdg.be.evalebike.service;

import kdg.be.evalebike.domain.BikeComponent;
import kdg.be.evalebike.domain.BikeFunctionalCheck;
import kdg.be.evalebike.domain.FunctionalStatus;

import java.util.Map;

public interface BikeFunctionalCheckService {
    BikeFunctionalCheck createCheck(BikeFunctionalCheck check, Map<BikeComponent, FunctionalStatus> componentStatuses);
    BikeFunctionalCheck findLatestCheck(int bikeId);
}
