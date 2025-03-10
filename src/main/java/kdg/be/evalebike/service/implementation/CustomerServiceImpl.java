package kdg.be.evalebike.service.implementation;

import kdg.be.evalebike.Exception.NotFoundException;
import kdg.be.evalebike.domain.Customer;
import kdg.be.evalebike.repository.CustomerRepository;
import kdg.be.evalebike.repository.TechnicianRepository;
import kdg.be.evalebike.service.CustomerService;
import org.springframework.stereotype.Service;


@Service
public class CustomerServiceImpl implements CustomerService {

    private final CustomerRepository customerRepository;
    private final TechnicianRepository technicianRepository;

    public CustomerServiceImpl(CustomerRepository customerRepository, TechnicianRepository technicianRepository) {
        this.customerRepository = customerRepository;
        this.technicianRepository = technicianRepository;
    }

    @Override
    public void remote(Integer customerId) {
        // Find customer or throw exception if not found
        final Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> NotFoundException.forCustomer(customerId));

        // Nullify the reference to the technician (Optional)
        customer.setTechnician(null);
        customerRepository.save(customer);

        // Delete customer from the database
        customerRepository.delete(customer);

    }
}
