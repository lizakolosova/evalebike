package kdg.be.evalebike;

import kdg.be.evalebike.domain.Admin;
import kdg.be.evalebike.domain.SuperAdmin;
import kdg.be.evalebike.domain.Technician;
import kdg.be.evalebike.domain.UserStatus;
import kdg.be.evalebike.repository.*;
import org.springframework.stereotype.Component;

@Component
public class TestHelper {

    private final AdminRepository adminRepository;
    private final BenchRepository benchRepository;
    private final TechnicianRepository technicianRepository;
    private final UserAccountRepository userAccountRepository;
    private final SuperAdminRepository superAdminRepository;

    public TestHelper(AdminRepository adminRepository, BenchRepository benchRepository, TechnicianRepository technicianRepository, UserAccountRepository userAccountRepository, SuperAdminRepository superAdminRepository) {
        this.adminRepository = adminRepository;
        this.benchRepository = benchRepository;
        this.technicianRepository = technicianRepository;
        this.userAccountRepository = userAccountRepository;
        this.superAdminRepository = superAdminRepository;
    }

    public void cleanUp() {
        adminRepository.deleteAll();
        benchRepository.deleteAll();
        technicianRepository.deleteAll();
        userAccountRepository.deleteAll();
    }

    public SuperAdmin createSuperAdmin() {
        var superAdmin = new SuperAdmin();
        superAdmin.setEmail("admin@kdg.be");
        superAdmin.setPassword("password");
        superAdmin.setStatus(UserStatus.APPROVED);
        return superAdminRepository.save(superAdmin);
    }

    public Technician createTechnician() {
        var technician = new Technician();
        technician.setEmail("tech@kdg.be");
        technician.setPassword("password");
        technician.setName("Tech");
        technician.setSurname("User");
        technician.setPhoneNumber("987654321");
        technician.setStatus(UserStatus.APPROVED);
        return technicianRepository.save(technician);
    }
}
