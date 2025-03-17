package kdg.be.evalebike.service.implementation;


import kdg.be.evalebike.domain.Customer;
import kdg.be.evalebike.exception.NotFoundException;
import kdg.be.evalebike.repository.CustomerRepository;
import kdg.be.evalebike.repository.TechnicianRepository;
import kdg.be.evalebike.service.CustomerService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;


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
                .orElseThrow(() -> NotFoundException.forCustomer(customerId));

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
}
