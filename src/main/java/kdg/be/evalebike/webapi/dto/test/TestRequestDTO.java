package kdg.be.evalebike.webapi.dto.test;

import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class TestRequestDTO  {
        String testType;
        double batteryCapacity;
        double maxSupport;
        double enginePowerMax;
        double enginePowerNominal;
        double engineTorque;
        Integer benchId;
        Long bikeId;
}



