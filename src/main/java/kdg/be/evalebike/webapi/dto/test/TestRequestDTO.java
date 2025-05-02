package kdg.be.evalebike.webapi.dto.test;

import jakarta.validation.constraints.*;

public record TestRequestDTO(
        @NotBlank
        String testType,

        @Positive
        double batteryCapacity,

        @Positive
        double maxSupport,

        @Positive
        double enginePowerMax,

        @Positive
        double enginePowerNominal,

        @Positive
        double engineTorque,

        @Positive
        Integer benchId,

        @Positive
        Integer bikeId
) {}



