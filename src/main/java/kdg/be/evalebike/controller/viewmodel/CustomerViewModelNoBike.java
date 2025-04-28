package kdg.be.evalebike.controller.viewmodel;

import kdg.be.evalebike.domain.Bike;
import kdg.be.evalebike.domain.Customer;

import java.util.List;

public record CustomerViewModelNoBike (
        Integer id,
        String name,
        String surname,
        String phoneNumber,
        String email
) {
    public static CustomerViewModelNoBike fromCustomer(Customer customer) {
        return new CustomerViewModelNoBike(
                customer.getId(),
                customer.getName(),
                customer.getSurname(),
                customer.getPhoneNumber(),
                customer.getEmail()
        );
    }
}
