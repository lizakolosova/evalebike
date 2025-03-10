package kdg.be.evalebike.service;

import kdg.be.evalebike.domain.Customer;

public interface CustomerService {
     void remove(Integer customerId);
     Customer save(Customer customer);
}
