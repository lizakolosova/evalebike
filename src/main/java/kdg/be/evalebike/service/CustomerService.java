package kdg.be.evalebike.service;

import kdg.be.evalebike.controller.DTO.CustomerBikeDTO;

import kdg.be.evalebike.domain.Bike;
import kdg.be.evalebike.domain.Customer;
import kdg.be.evalebike.repository.BikeRepository;
import kdg.be.evalebike.repository.CustomerRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

public interface CustomerService {

    List<Customer> getAllCustomers();
    void saveCustomerAndBike(CustomerBikeDTO customerBikeDTO) ;

}
