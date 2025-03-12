package kdg.be.evalebike.service.implementation;

import kdg.be.evalebike.controller.DTO.CustomerBikeDTO;
import kdg.be.evalebike.domain.Bike;
import kdg.be.evalebike.domain.Customer;
import kdg.be.evalebike.domain.PasswordHandler;
import kdg.be.evalebike.repository.BikeRepository;
import kdg.be.evalebike.repository.CustomerRepository;
import kdg.be.evalebike.service.CustomerService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
public class CustomerServiceImpl implements CustomerService {


    private final CustomerRepository customerRepository;
    private final BikeRepository bikeRepository;

    public CustomerServiceImpl(CustomerRepository customerRepository, BikeRepository bikeRepository) {
        this.customerRepository = customerRepository;
        this.bikeRepository=bikeRepository;
    }

    @Transactional
    @Override
    public void saveCustomerAndBike(CustomerBikeDTO customerBikeDTO) {
        Customer customer = new Customer();
        customer.setName(customerBikeDTO.customerName());
        customer.setSurname(customerBikeDTO.customerSurname());
        customer.setEmail(customerBikeDTO.customerEmail());
        customer.setPhoneNumber(customerBikeDTO.customerPhone());
        //customer.setPassword(customerBikeDTO.customerPassword());
        PasswordHandler handler = PasswordHandler.instance;
        customer.setPassword(handler.hashPassword(customerBikeDTO.customerPassword(), handler.generateSalt()));
        customer.setCreatedDate(LocalDate.now());
        //customerRepository.save(customer);

        Bike bike = new Bike();
        bike.setBrand(customerBikeDTO.bikeBrand());
        bike.setMotorType(customerBikeDTO.motorType());
        bike.setDescription(customerBikeDTO.visualInspection());
        bike.setCustomer(customer);

        customer.addBike(bike);
        customerRepository.save(customer);
        bikeRepository.save(bike);
    }

    @Override
    public List<Customer> getAllCustomers() {
        return customerRepository.findAll();
    }
}
