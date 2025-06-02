package kdg.be.evalebike.repository;

import kdg.be.evalebike.domain.CustomerTechnician;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CustomerTechnicianRepository extends JpaRepository<CustomerTechnician, Integer> {
    @Query("SELECT ct.customer.id FROM CustomerTechnician ct WHERE ct.technician.id = :technicianId")
    List<Integer> findCustomerIdsByTechnicianId(@Param("technicianId") Integer technicianId);
    @Query("SELECT ct.customer.id  FROM CustomerTechnician ct WHERE ct.technician.id IN :technicianIds")
    List<Integer> findCustomerIdsByTechnicianIds(@Param("technicianIds") List<Integer> technicianIds);
    Optional<CustomerTechnician> findByCustomerIdAndTechnicianId(int customerId, int technicianId);
    void deleteByCustomerId(int customerId);
    void deleteByTechnicianId(int technicianId);
}

