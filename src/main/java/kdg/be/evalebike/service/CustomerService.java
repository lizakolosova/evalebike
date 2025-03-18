package kdg.be.evalebike.service;

import kdg.be.evalebike.domain.Customer;

import java.util.List;

public interface CustomerService {
     void remove(Integer customerId);
     Customer save(Customer customer);
     List<Customer> findAll();
     List<Customer> filterCustomers(String name, String surname, String email, int technicianId);
}
