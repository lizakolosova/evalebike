package kdg.be.evalebike.service;

import kdg.be.evalebike.domain.Admin;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AdminInt extends JpaRepository<Admin, Long> {

    List<Admin> findByName(String name);
    List<Admin> findBySurname(String surname);
    List<Admin> findByNumber(String number);


}
