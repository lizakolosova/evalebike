package kdg.be.evalebike.controller.viewmodel;

import kdg.be.evalebike.domain.Bike;

import java.util.List;

public record BikesViewModel(List<BikeViewModel> bikes) {
    public static BikesViewModel from( final List<Bike> bikes) {
        final var bikesViewModel = bikes.stream().map(BikeViewModel::fromBike).toList();
        return new BikesViewModel(bikesViewModel);
    }
}
