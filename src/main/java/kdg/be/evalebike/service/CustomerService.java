package kdg.be.evalebike.service;

import kdg.be.evalebike.service.DTO.CustomerBikeDTO;

import kdg.be.evalebike.domain.Customer;

import java.util.List;

public interface CustomerService {

    List<Customer> getAllCustomers();
    void saveCustomerAndBike(CustomerBikeDTO customerBikeDTO) ;

}
