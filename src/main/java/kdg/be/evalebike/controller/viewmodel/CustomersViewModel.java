package kdg.be.evalebike.controller.viewmodel;

import kdg.be.evalebike.domain.Customer;

import java.util.List;

public record CustomersViewModel(List<CustomerViewModel> customers) {
    public static CustomersViewModel from(List<Customer> customers) {
        final var customerViewModels = customers.stream()
                .map(CustomerViewModel::fromCustomer)
                .toList();
        return new CustomersViewModel(customerViewModels);
    }
}