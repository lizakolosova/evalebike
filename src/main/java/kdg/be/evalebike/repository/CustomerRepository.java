package kdg.be.evalebike.repository;

import kdg.be.evalebike.domain.Customer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface CustomerRepository extends JpaRepository<Customer, Integer> {
    Optional<Customer> findByEmail(String email);
    void removeCustomerById (final int id);
    //I had a conflict here
}
