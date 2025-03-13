package kdg.be.evalebike.service.implementation;

import kdg.be.evalebike.service.DTO.CustomerBikeDTO;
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
import java.util.Optional;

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
        customer.setName(customerBikeDTO.getCustomerName());
        customer.setSurname(customerBikeDTO.getCustomerSurname());
        customer.setEmail(customerBikeDTO.getCustomerEmail());
        customer.setPhoneNumber(customerBikeDTO.getCustomerPhone());
        //customer.setPassword(customerBikeDTO.customerPassword());
        PasswordHandler handler = PasswordHandler.instance;
        customer.setPassword(handler.hashPassword(customerBikeDTO.getCustomerPassword(), handler.generateSalt()));
        customer.setCreatedDate(LocalDate.now());
        //customerRepository.save(customer);

        Bike bike = new Bike();
        bike.setBrand(customerBikeDTO.getBikeBrand());
        bike.setMotorType(customerBikeDTO.getMotorType());
        bike.setDescription(customerBikeDTO.getVisualInspection());
        bike.setCustomer(customer);

        customer.addBike(bike);
        customerRepository.save(customer);
        bikeRepository.save(bike);
    }

    @Override
    public List<Customer> getAllCustomers() {
        return customerRepository.findAll();
    }

    @Override
    public Optional<Customer> getCustomerById(int id) {
        return customerRepository.findById(id);
    }

    @Transactional
    @Override
    public boolean deleteCustomerById(int id) {
        Optional<Customer> customer = customerRepository.findById(id);
        if (customer.isPresent()) {
            customerRepository.delete(customer.get());
            //delete their bike as well by default?
            return true;
        }
        return false;
    }

    @Transactional
    @Override
    public boolean updateCustomerAndBike(int id, CustomerBikeDTO customerBikeDTO) { //update customer and their LASTT bike, we'll add edit bike by id in the bikecontroller
        Optional<Customer> existingCustomer = customerRepository.findById(id);

        if (existingCustomer.isPresent()) {
            Customer customer = existingCustomer.get();
            customer.setName(customerBikeDTO.getCustomerName());
            customer.setSurname(customerBikeDTO.getCustomerSurname());
            customer.setEmail(customerBikeDTO.getCustomerEmail());
            customer.setPhoneNumber(customerBikeDTO.getCustomerPhone());

            PasswordHandler handler = PasswordHandler.instance;
            customer.setPassword(handler.hashPassword(customerBikeDTO.getCustomerPassword(), handler.generateSalt()));

            Bike bike = customer.getLastBike();
            if (bike != null) {
                bike.setBrand(customerBikeDTO.getBikeBrand());
                bike.setMotorType(customerBikeDTO.getMotorType());
                bike.setDescription(customerBikeDTO.getVisualInspection());
                bikeRepository.save(bike);
            }

            customerRepository.save(customer);
            return true;
        }
        return false;
    }


}
