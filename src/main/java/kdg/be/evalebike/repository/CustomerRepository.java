package kdg.be.evalebike.repository;

import kdg.be.evalebike.domain.Customer;
import kdg.be.evalebike.domain.Technician;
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
select c from Customer c where LOWER(c.name)
 LIKE LOWER(CONCAT('%', :name, '%'))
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


    @Query("SELECT c FROM Customer c WHERE "
            + "(:id IS NULL OR c.id = :id) "
            + "AND (LOWER(c.name) LIKE LOWER(CONCAT('%', :name, '%')) OR :name IS NULL) "
            + "AND (LOWER(c.surname) LIKE LOWER(CONCAT('%', :surname, '%')) OR :surname IS NULL) "
            + "AND (LOWER(c.email) LIKE LOWER(CONCAT('%', :email, '%')) OR :email IS NULL) "
            + "AND (c.technician.id = :technicianId OR :technicianId = 0)")
    List<Customer> findCustomersByFilters(@Param("id") Integer id,
                                          @Param("name") String name,
                                          @Param("surname") String surname,
                                          @Param("email") String email,
                                          @Param("technicianId") Integer technicianId);

    @Query("""
    SELECT c
    FROM Customer c
    JOIN FETCH c.bikes b
    JOIN FETCH c.technician t
    WHERE t.location.id = :locationId
""")
    List<Customer> findByLocationIdWithBikes(@Param("locationId") Integer locationId);

}

