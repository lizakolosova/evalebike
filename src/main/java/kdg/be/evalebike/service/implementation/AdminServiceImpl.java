package kdg.be.evalebike.service.implementation;

import jakarta.transaction.Transactional;
import kdg.be.evalebike.domain.Admin;
import kdg.be.evalebike.domain.UserStatus;
import kdg.be.evalebike.exception.NotFoundException;
import kdg.be.evalebike.repository.AdminRepository;
import kdg.be.evalebike.repository.LocationRepository;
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
    private final LocationRepository locationRepository;

    public AdminServiceImpl(AdminRepository adminRepository, PasswordEncoder passwordEncoder, LocationRepository locationRepository) {
        this.adminRepository = adminRepository;
        this.passwordEncoder = passwordEncoder;
        this.locationRepository = locationRepository;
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
    public Admin patch(Integer adminId, String email, String name, String surname, String phoneNumber) {
        Admin admin = adminRepository.findById(adminId)
                .orElseThrow(() -> new NotFoundException("Admin not found with id: " + adminId));

        if (email != null && !email.isEmpty()) {
            admin.setEmail(email);
        }
        if (name != null && !name.isEmpty()) {
            admin.setName(name);
        }
        if (surname != null && !surname.isEmpty()) {
            admin.setSurname(surname);
        }
        if (phoneNumber != null && !phoneNumber.isEmpty()) {
            admin.setPhoneNumber(phoneNumber);
        }

        log.info("Admin patched: {}", admin.getEmail());
        return adminRepository.save(admin);
    }

    @Override
    public void remove(int id) {
        locationRepository.deleteByAdminId(id);
        adminRepository.deleteById(id);
    }

    @Override
    public List<Admin> findAllAdmins() {
        return this.adminRepository.findAll();
    }

    @Override
    public Admin getAdmin(int adminId) {
        return adminRepository.findById(adminId)
                .orElseThrow(() -> new RuntimeException("Admin not found with id: " + adminId));
    }

}
