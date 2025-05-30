package kdg.be.evalebike.controller.viewmodel;

import kdg.be.evalebike.domain.Bike;
import kdg.be.evalebike.domain.BikeComponentStatus;

import java.util.List;

public record BikeWithFunctionalPerformanceViewModel(
        Integer id,
        String brand,
        String motorType,
        String description,
        List<BikeComponentStatus> componentStatuses

) {
    public static BikeWithFunctionalPerformanceViewModel fromBike(Bike bike) {
        return new BikeWithFunctionalPerformanceViewModel(
                bike.getId(),
                bike.getBrand(),
                bike.getMotorType(),
                bike.getDescription(),
                bike.getChecks().stream()
                        .flatMap(check -> check.getComponentStatuses().stream())
                        .toList());
    }
}
