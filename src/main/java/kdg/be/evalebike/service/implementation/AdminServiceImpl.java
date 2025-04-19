package kdg.be.evalebike.service.implementation;

import jakarta.transaction.Transactional;
import kdg.be.evalebike.domain.Admin;
import kdg.be.evalebike.domain.UserStatus;
import kdg.be.evalebike.repository.AdminRepository;
import kdg.be.evalebike.service.AdminService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;


@Slf4j
@Service
@Transactional
public class AdminServiceImpl implements AdminService {

    private final AdminRepository adminRepository;
    private final PasswordEncoder passwordEncoder;

    public AdminServiceImpl(AdminRepository adminRepository, PasswordEncoder passwordEncoder) {
        this.adminRepository = adminRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public Admin add(String name, String surname, String email, String phoneNumber, String password, UserStatus status) {
        final Admin admin = new Admin();
        admin.setName(name);
        admin.setSurname(surname);
        admin.setEmail(email);
        admin.setPhoneNumber(phoneNumber);
        admin.setPassword(passwordEncoder.encode(password));
        admin.setCreatedDate(LocalDate.now());
        admin.setStatus(status);
        log.info("Admin added: {}", admin.getEmail());
        return adminRepository.save(admin);
    }

    @Override
    public Admin find(String email) {
       return adminRepository.findByEmail(email).orElseThrow(RuntimeException::new);
    }

    @Override
    public void removeAdmin(int id) {
        adminRepository.deleteById(id);
    }

    @Override
    public List<Admin> findAllAdmins() {
        return this.adminRepository.findAll();
    }

}
