package kdg.be.evalebike.repository;

import kdg.be.evalebike.domain.Admin;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AdminRepository extends JpaRepository<Admin, Integer> {
    Optional<Admin> findByEmail(String email);
    List<Admin> findBySurname(String surname);
    List<Admin> findByPhoneNumber(String phoneNumber);
}
