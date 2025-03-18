package kdg.be.evalebike.service.implementation;

import kdg.be.evalebike.domain.Customer;
import kdg.be.evalebike.repository.CustomerRepository;
import kdg.be.evalebike.repository.TechnicianRepository;
import kdg.be.evalebike.service.CustomerService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;


@Service
public class CustomerServiceImpl implements CustomerService {

    private final CustomerRepository customerRepository;
    private final TechnicianRepository technicianRepository;
    private final Logger logger = LoggerFactory.getLogger(CustomerServiceImpl.class
    );

    public CustomerServiceImpl(CustomerRepository customerRepository, TechnicianRepository technicianRepository) {
        this.customerRepository = customerRepository;
        this.technicianRepository = technicianRepository;
    }

    @Override
    public void remove(Integer customerId) {
        // Find customer or throw exception if not found
        final Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> new RuntimeException("Customer not found"));

        // Nullify the reference to the technician (Optional)
        customer.setTechnician(null);
        customerRepository.save(customer);

        // Delete customer from the database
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
    public List<Customer> findAll() {
        return customerRepository.findAll();
    }
    public List<Customer> filterCustomers(String name, String surname, String email, int technicianId) {
        logger.info("Filtering customers by - Name: {}, Surname: {}, Technician ID: {}", name, surname, technicianId);

        if (name != null && !name.isEmpty()) {
            logger.info("Filtering by name: {}", name);
            return customerRepository.filterCustomerByFirstName(name);
        }
        if (surname != null && !surname.isEmpty()) {
            logger.info("Filtering by surname: {}", surname);
            return customerRepository.filterCustomerBySurname(surname);
        }
        if(email != null && !email.isEmpty()) {
            logger.info("Filtering by email: {}", email);
            return customerRepository.findByEmailCustomer(email);
        }
        if (technicianId > 0) {
            logger.info("Filtering by technicianId: {}", technicianId);
            return customerRepository.filterCustomerByTechnicianID(technicianId);
        }

        logger.info("No filters applied, returning all customers");
        return customerRepository.findAll();
    }


}
