package kdg.be.evalebike.service;

import kdg.be.evalebike.domain.Customer;
import kdg.be.evalebike.service.DTO.CustomerBikeDTO;

import java.util.List;
import java.util.Optional;

public interface CustomerService {


    List<Customer> getAllCustomers();
    Optional<Customer> getCustomerById(int id);
    boolean deleteCustomerById(int id);
    void saveCustomerAndBike(CustomerBikeDTO customerBikeDTO) ;
    boolean updateCustomerAndBike(int id, CustomerBikeDTO customerBikeDTO);
    void remove(Integer customerId);
    Customer save(Customer customer);


}
