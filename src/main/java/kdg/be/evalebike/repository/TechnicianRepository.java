package kdg.be.evalebike.repository;

import kdg.be.evalebike.domain.Admin;
import kdg.be.evalebike.domain.Technician;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface TechnicianRepository extends JpaRepository<Technician, Integer> {
    Optional<Technician> findByEmail(String email);

    @Query("""
    SELECT DISTINCT t
    FROM Technician t
    LEFT JOIN FETCH t.customers c
    LEFT JOIN FETCH c.bikes b
    WHERE t.id = :id
""")
    Technician findCustomersByIdWithBikes(Integer id);

}

