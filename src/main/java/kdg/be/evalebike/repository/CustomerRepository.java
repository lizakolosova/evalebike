package kdg.be.evalebike.repository;

import kdg.be.evalebike.domain.Customer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CustomerRepository extends JpaRepository<Customer, Integer> {
    Optional<Customer> findByEmail(String email);
    @Query("""
        SELECT c
        FROM Customer c
        LEFT JOIN FETCH c.bikes
        WHERE c.id IN :customerIds
    """)
    List<Customer> findByIdInWithBikes(@Param("customerIds") List<Integer> customerIds);
    @Query("""
        SELECT c
        FROM Customer c
        LEFT JOIN FETCH c.bikes
        WHERE c.email = :email
    """)
    Customer findByEmailWithBikes(@Param("email") String email);
}

