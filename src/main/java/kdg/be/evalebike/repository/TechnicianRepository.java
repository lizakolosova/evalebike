package kdg.be.evalebike.repository;

import kdg.be.evalebike.domain.Admin;
import kdg.be.evalebike.domain.Technician;
import kdg.be.evalebike.domain.UserStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TechnicianRepository extends JpaRepository<Technician, Integer> {
    Optional<Technician> findByEmail(String email);
    List<Technician> findByStatus(UserStatus userStatus);
}

