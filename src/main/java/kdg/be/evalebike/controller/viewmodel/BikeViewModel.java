package kdg.be.evalebike.controller.viewmodel;

import kdg.be.evalebike.domain.Bike;

public record BikeViewModel(
        Integer id,
        String brand,
        String motorType,
        String description,
        Integer customerId
) {
    public static BikeViewModel fromBike(Bike bike) {
        return new BikeViewModel(
                bike.getId(),
                bike.getBrand(),
                bike.getMotorType(),
                bike.getDescription(),
                bike.getCustomer() != null ? bike.getCustomer().getId() : null
        );
    }
}
