package kdg.be.evalebike.service;

import kdg.be.evalebike.controller.viewmodel.BikeViewModel;
import kdg.be.evalebike.domain.Bike;
import kdg.be.evalebike.domain.Customer;
import kdg.be.evalebike.security.CustomUserDetails;

import java.util.List;
import java.util.Map;
import java.util.Optional;

public interface CustomerService {

    void remove(Integer customerId);
    Customer save(Customer customer, CustomUserDetails userDetails);
    Customer getByID(Integer id);
    List<Customer> getAllCustomers();
    List<Customer> filterCustomers(Integer id, String name, String surname, String email, Integer technicianId);
    Customer getCustomerByEmail(String email);
    Customer patch(final Integer customerId, final String email, final String name, final String surname, final String phoneNumber);
    Map<String, Object> getTestResultForCustomer(Integer testExecutionId);
    List<Map<String, Object>> getTestHistoryForCustomer(String username);
    byte[] exportTestToPdf(Integer testExecutionId);
}