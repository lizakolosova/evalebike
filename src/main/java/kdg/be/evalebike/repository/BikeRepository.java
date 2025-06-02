package kdg.be.evalebike.repository;

import kdg.be.evalebike.domain.Bike;
import kdg.be.evalebike.domain.Customer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface BikeRepository extends JpaRepository<Bike, Integer> {

    List<Bike> findByCustomerId(Integer customerId);

    @Modifying
    @Query("DELETE FROM Bike b WHERE b.customer.id = :customerId")
    void deleteByCustomerId(@Param("customerId") Integer customerId);

    @Query("SELECT b FROM Bike b JOIN FETCH b.customer c JOIN FETCH c.customerTechnicians ct WHERE ct.technician.id = :technicianId")
    List<Bike> selectByTechnicianId(@Param("technicianId") Integer technicianId);

    @Query("SELECT b FROM Bike b " +
            "LEFT JOIN FETCH b.inspectionResults " +
            "LEFT JOIN FETCH b.checks " +
            "WHERE b.id = :id")
    Optional<Bike> findByIdWithCollections(@Param("id") Integer id);
}
