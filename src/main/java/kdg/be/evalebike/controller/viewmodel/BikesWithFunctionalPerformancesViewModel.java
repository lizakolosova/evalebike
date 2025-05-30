package kdg.be.evalebike.controller.viewmodel;

import kdg.be.evalebike.domain.Bike;

import java.util.List;

public record BikesWithFunctionalPerformancesViewModel(List<BikeWithFunctionalPerformanceViewModel> bikes) {
    public static BikesWithFunctionalPerformancesViewModel from( final List<Bike> bikes) {
        final var bikesViewModel = bikes.stream().map(BikeWithFunctionalPerformanceViewModel::fromBike).toList();
        return new BikesWithFunctionalPerformancesViewModel(bikesViewModel);
    }
}
