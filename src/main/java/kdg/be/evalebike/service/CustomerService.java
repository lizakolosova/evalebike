package kdg.be.evalebike.service;

import kdg.be.evalebike.controller.viewmodel.BikeViewModel;
import kdg.be.evalebike.domain.Bike;
import kdg.be.evalebike.domain.Customer;

import java.util.List;
import java.util.Map;
import java.util.Optional;

public interface CustomerService {

    void remove(Integer customerId);
    Customer save(Customer customer);
    Customer getByID(Integer id);
    List<Customer> getAllCustomers();
    List<Customer> filterCustomers(Integer id, String name, String surname, String email, Integer technicianId);
    List<Customer> findAll();
    Optional<Customer> getCustomerByEmail(String email);
    Optional<Bike> getBikesForCustomer(Integer customerId);
    Customer patch(final Integer customerId, final String email, final String name, final String surname, final String phoneNumber);
    Map<String, Object> getTestResultForCustomer(Integer testExecutionId);
    List<Map<String, Object>> getTestHistoryForCustomer(String username);
}