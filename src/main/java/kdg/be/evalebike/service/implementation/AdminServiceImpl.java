//package kdg.be.evalebike.service.implementation;
//
//import kdg.be.evalebike.domain.Admin;
//import kdg.be.evalebike.domain.PasswordHandler;
//import kdg.be.evalebike.domain.SuperAdmin;
//import kdg.be.evalebike.repository.AdminRepository;
//import kdg.be.evalebike.repository.SuperAdminRepository;
//import kdg.be.evalebike.service.AdminService;
////import kdg.be.evalebike.service.PasswordService;
//import kdg.be.evalebike.service.PasswordService;
//import lombok.extern.slf4j.Slf4j;
//import org.springframework.stereotype.Service;
//
//import java.time.LocalDate;
//import java.util.List;
//
//
//@Slf4j
//@Service
//public class AdminServiceImpl implements AdminService {
//
//    private final AdminRepository adminRepository;
//    private final PasswordService passwordService;
//    private final SuperAdminRepository superAdminRepository;
//
//    public AdminServiceImpl(AdminRepository adminRepository, PasswordService passwordService, SuperAdminRepository superAdminRepository) {
//        this.adminRepository = adminRepository;
//        this.passwordService = passwordService;
//        this.superAdminRepository = superAdminRepository;
//    }
//
//    @Override
//    public Admin add(String name, String surname, String email, String phoneNumber, String password) {
//        final Admin admin = new Admin();
//        admin.setName(name);
//        admin.setSurname(surname);
//        admin.setEmail(email);
//        admin.setPhoneNumber(phoneNumber);
//        admin.setPassword(passwordService.encode(password));
//        admin.setCreatedDate(LocalDate.now());
//        log.info("Admin added: {}", admin.getEmail());
//        return adminRepository.save(admin);
//    }
//
//    @Override
//    public void removeAdmin(int id) {
//        adminRepository.deleteById(id);
//    }
//
//    @Override
//    public List<Admin> findAllAdmins() {
//        return this.adminRepository.findAll();
//    }
//
//    @Override
//    public boolean authenticate(String username, String password) {
//        return false;
//    }
//}
