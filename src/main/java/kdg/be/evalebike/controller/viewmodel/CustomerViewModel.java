package kdg.be.evalebike.controller.viewmodel;

import kdg.be.evalebike.domain.Bike;
import kdg.be.evalebike.domain.Customer;

import java.util.List;

public record CustomerViewModel(
        Integer id,
        String name,
        String surname,
        String phoneNumber,
        List<Integer> bikesIds
) {
    public static CustomerViewModel fromCustomer(Customer customer) {
        return new CustomerViewModel(
                customer.getId(),
                customer.getName(),
                customer.getSurname(),
                customer.getPhoneNumber(),
                customer.getBikes().stream()
                        .map(Bike::getId)
                        .toList()
        );
    }

}
