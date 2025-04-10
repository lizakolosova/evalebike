package kdg.be.evalebike.service.implementation;

import kdg.be.evalebike.domain.Bike;
import kdg.be.evalebike.domain.Customer;
import kdg.be.evalebike.repository.BikeRepository;
import kdg.be.evalebike.repository.CustomerRepository;
import kdg.be.evalebike.service.CustomerService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import java.util.ArrayList;
import java.util.Optional;
import java.util.stream.Collectors;


@Service
@Transactional
public class CustomerServiceImpl implements CustomerService {

    private final CustomerRepository customerRepository;
    private final BikeRepository bikeRepository;
    private final Logger logger = LoggerFactory.getLogger(CustomerServiceImpl.class
    );

    public CustomerServiceImpl(CustomerRepository customerRepository, BikeRepository bikeRepository) {
        this.customerRepository = customerRepository;
        this.bikeRepository = bikeRepository;
    }

    @Override
    public void remove(Integer customerId) {
        // Find customer or throw exception if not found
        final Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> new RuntimeException("Customer not found"));

        // Nullify the reference to the technician
        customer.setTechnician(null);
        customerRepository.save(customer);

        // Delete bikes associated with the customer manually (if cascade is not enabled)
        List<Bike> bikes = customer.getBikes();
        if (bikes != null) {
            bikeRepository.deleteByCustomerId(customerId);  // Delete all bikes associated with the customer
        }
        customerRepository.delete(customer);
    }

    @Override
    public Customer save(Customer customer) {
        logger.info("Create new customer");
        try {
            if (customer.getName() == null || customer.getName().isEmpty()) {
                logger.error("Customer name is invalid: {}", customer.getName());
                throw new RuntimeException();
            }
            return customerRepository.save(customer);
        } catch (RuntimeException e) {
            logger.error(e.getMessage());
            throw e;
        }
    }

    @Override
    public Customer getByID(Integer id) {
        return customerRepository.findById(id).orElseThrow(() -> new RuntimeException("Customer not found"));
    }

    @Override
    public List<Customer> getAllCustomers() {
        return customerRepository.findAll();
    }

    @Override
    public List<Customer> findAll() {
        return customerRepository.findAll();
    }

    @Override
    public Optional<Customer> getCustomerByEmail(String email) {
        return customerRepository.findByEmail(email);
    }

    @Override
    public Optional<Bike> getBikesForCustomer(Integer customerId) {
        return bikeRepository.findByCustomerId(customerId);
    }

    @Override
    public Customer patch(Integer customerId, String email, String name, String surname, String phoneNumber) {
        final Customer customer = getByID(customerId);
        if (email != null && !email.isEmpty()) {
            customer.setEmail(email);
        }
        if (name != null && !name.isEmpty()) {
            customer.setName(name);
        }
        if (surname != null && !surname.isEmpty()) {
            customer.setSurname(surname);
        }
        if (phoneNumber != null && !phoneNumber.isEmpty()) {
            customer.setPhoneNumber(phoneNumber);
        }
        return customer;
    }

    @Override
    public List<Customer> filterCustomers(Integer id, String name, String surname, String email, Integer technicianId) {
        logger.info("Filtering customers by - Name: {}, Surname: {}, Technician ID: {}", name, surname, technicianId);

        List<Customer> customers = new ArrayList<>();

        // Apply name filter if provided
        if (name != null && !name.isEmpty()) {
            logger.info("Filtering by name: {}", name);
            customers.addAll(customerRepository.filterCustomerByFirstName(name));
        }

        // Apply surname filter if provided
        if (surname != null && !surname.isEmpty()) {
            logger.info("Filtering by surname: {}", surname);
            customers.addAll(customerRepository.filterCustomerBySurname(surname));
        }

        // Apply email filter if provided
        if (email != null && !email.isEmpty()) {
            logger.info("Filtering by email: {}", email);
            customers.addAll(customerRepository.findByEmailCustomer(email));
        }

        // Apply technicianId filter if provided
        if (technicianId != null && technicianId > 0) {
            logger.info("Filtering by technicianId: {}", technicianId);
            customers.addAll(customerRepository.filterCustomerByTechnicianID(technicianId));
        }

        // Remove duplicates and return the final list
        if (customers.isEmpty()) {
            logger.info("No filters applied, returning all customers");
            return new ArrayList<>();  // Return empty list if no filters
        }

        // Remove duplicates (if any)
        return customers.stream().distinct().collect(Collectors.toList());
    }


}