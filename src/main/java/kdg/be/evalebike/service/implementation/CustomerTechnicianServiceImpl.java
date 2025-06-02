package kdg.be.evalebike.service.implementation;

import jakarta.transaction.Transactional;
import kdg.be.evalebike.domain.Customer;
import kdg.be.evalebike.domain.CustomerTechnician;
import kdg.be.evalebike.domain.Technician;
import kdg.be.evalebike.exception.NotFoundException;
import kdg.be.evalebike.repository.CustomerRepository;
import kdg.be.evalebike.repository.CustomerTechnicianRepository;
import kdg.be.evalebike.repository.TechnicianRepository;
import kdg.be.evalebike.service.CustomerTechnicianService;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@Transactional
public class CustomerTechnicianServiceImpl implements CustomerTechnicianService {

    private final CustomerTechnicianRepository customerTechnicianRepository;
    private final CustomerRepository customerRepository;
    private final TechnicianRepository technicianRepository;

    public CustomerTechnicianServiceImpl(CustomerTechnicianRepository customerTechnicianRepository, CustomerRepository customerRepository, TechnicianRepository technicianRepository) {
        this.customerTechnicianRepository = customerTechnicianRepository;
        this.customerRepository = customerRepository;
        this.technicianRepository = technicianRepository;
    }

    @Override
    public CustomerTechnician save(int customerId, int technicianId) {
        Optional<CustomerTechnician> existing = customerTechnicianRepository.findByCustomerIdAndTechnicianId(customerId, technicianId);
        if (existing.isPresent()) {
            return existing.get();
        }
        CustomerTechnician customerTechnician = new CustomerTechnician();
        Customer customer = customerRepository.findById(customerId).orElseThrow();
        Technician technician = technicianRepository.findById(technicianId).orElseThrow();
        customerTechnician.setCustomer(customer);
        customerTechnician.setTechnician(technician);
        return customerTechnicianRepository.save(customerTechnician);
    }
}
