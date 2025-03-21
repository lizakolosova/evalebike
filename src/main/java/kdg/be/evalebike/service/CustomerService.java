package kdg.be.evalebike.service;

import kdg.be.evalebike.domain.Customer;

import java.util.List;

public interface CustomerService {

    void remove(Integer customerId);
    Customer save(Customer customer);
    Customer getByID(Integer id);
    List<Customer> getAllCustomers();
//    List<Customer> getAllCustomers();
//    Optional<Customer> getCustomerById(int id);
//    boolean deleteCustomerById(int id);
//    void saveCustomerAndBike(CustomerBikeDTO customerBikeDTO) ;
//    boolean updateCustomerAndBike(int id, CustomerBikeDTO customerBikeDTO);

}