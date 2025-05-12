package kdg.be.evalebike.controller.viewmodel;

import kdg.be.evalebike.domain.Customer;

public record CustomerViewModel(
        Integer id,
        String name,
        String surname,
        String phoneNumber,
        String email
) {
    public static CustomerViewModel fromCustomer(Customer customer) {
        return new CustomerViewModel(
                customer.getId(),
                customer.getName(),
                customer.getSurname(),
                customer.getPhoneNumber(),
                customer.getEmail()
        );
    }
}
