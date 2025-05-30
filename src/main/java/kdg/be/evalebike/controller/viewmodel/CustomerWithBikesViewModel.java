package kdg.be.evalebike.controller.viewmodel;

import kdg.be.evalebike.domain.Bike;
import kdg.be.evalebike.domain.Customer;

import java.util.List;

public record CustomerWithBikesViewModel(
        Integer id,
        String name,
        String surname,
        String phoneNumber,
        String email,
        List<Integer> bikesIds
) {
    public static CustomerWithBikesViewModel fromCustomer(Customer customer) {
        return new CustomerWithBikesViewModel(
                customer.getId(),
                customer.getName(),
                customer.getSurname(),
                customer.getPhoneNumber(),
                customer.getEmail(),
                customer.getBikes().stream()
                        .map(Bike::getId)
                        .toList()
        );
    }

}
