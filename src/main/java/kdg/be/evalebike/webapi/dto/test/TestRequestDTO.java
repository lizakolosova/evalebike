package kdg.be.evalebike.webapi.dto.test;

import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class TestRequestDTO {

    private String testType;
    private double batteryCapacity;
    private double maxSupport;
    private double enginePowerMax;
    private double enginePowerNominal;
    private double engineTorque;

    private Long benchId;

    private Integer bikeId;

    @Override
    public String toString() {
        return "TestRequest{" +
                "testType='" + testType + '\'' +
                ", batteryCapacity=" + batteryCapacity +
                ", maxSupport=" + maxSupport +
                ", enginePowerMax=" + enginePowerMax +
                ", enginePowerNominal=" + enginePowerNominal +
                ", engineTorque=" + engineTorque +
                '}';
    }
}


