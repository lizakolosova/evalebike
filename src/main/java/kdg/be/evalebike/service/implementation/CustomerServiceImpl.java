package kdg.be.evalebike.service.implementation;

import kdg.be.evalebike.domain.Customer;
import kdg.be.evalebike.repository.CustomerRepository;
import kdg.be.evalebike.service.CustomerService;

public class CustomerServiceImpl implements CustomerService {

    private CustomerRepository customerRepository;

    @Override
    public void remote(Integer customerId) {
        customerRepository.findById(customerId).ifPresent(customer -> {
            customerRepository.removeCustomerById(customerId);
        });
    }
}
