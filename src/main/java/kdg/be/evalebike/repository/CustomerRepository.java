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
    void removeCustomerById (final int id);

    @Query("""
select c from Customer c where LOWER(c.name) LIKE LOWER(CONCAT('%', :name, '%'))
""")
    List<Customer> filterCustomerByFirstName(@Param("name") final String name);

    @Query("""
select c from Customer c where LOWER(c.surname) LIKE LOWER(CONCAT('%', :surname, '%'))
""")
    List<Customer> filterCustomerBySurname(@Param("surname") final String surname);


    @Query("""
SELECT c FROM Customer c WHERE c.technician.id = :technicianId
""")
    List<Customer> filterCustomerByTechnicianID(@Param("technicianId") int technicianId);

    @Query("SELECT c FROM Customer c WHERE c.email = :email")
    List<Customer> findByEmailCustomer(@Param("email") String email);




}
