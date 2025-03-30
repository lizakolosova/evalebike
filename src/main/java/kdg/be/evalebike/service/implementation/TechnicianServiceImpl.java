package kdg.be.evalebike.service.implementation;

import jakarta.transaction.Transactional;
import kdg.be.evalebike.domain.Admin;
import kdg.be.evalebike.domain.Technician;
import kdg.be.evalebike.repository.AdminRepository;
import kdg.be.evalebike.repository.TechnicianRepository;
import kdg.be.evalebike.service.TechnicianService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;


@Service
@Transactional
public class TechnicianServiceImpl implements TechnicianService {
    private final TechnicianRepository technicianRepository;
    private final AdminRepository adminRepository;
    private final Logger logger = LoggerFactory.getLogger(TechnicianServiceImpl.class);

    public TechnicianServiceImpl(TechnicianRepository technicianRepository, AdminRepository adminRepository) {
        this.technicianRepository = technicianRepository;
        this.adminRepository = adminRepository;
    }

    @Override
    public Technician addTechnician(Technician technician) {
        logger.info("add Technician");
        try {
            if (technician.getEmail() == null || technician.getEmail().isEmpty()) {
                logger.info("technician email is empty");
                throw new RuntimeException("Email is empty"); // Add message to exception
            }

            // Fetch Admin by ID from the database
            Admin admin = adminRepository.findById(technician.getAdmin().getId())
                    .orElseThrow(() -> new RuntimeException("Admin not found"));


            // Associate Admin with Technician
            technician.setAdmin(admin);

            // Save Technician to the repository
            return technicianRepository.save(technician);

        } catch (RuntimeException e) {
            logger.error("add Technician failed", e);
            throw e; // Re-throw the exception after logging it
        }
    }

//    @Override
//    public Technician addTechnician(String name, String surname, String email, String phoneNumber, String password, Integer adminId) {
//        logger.info("add Technician");
//        try {
//            if ( email == null || email.isEmpty()) {
//                logger.info("technician email is empty");
//                throw new RuntimeException("Email is empty");
//            }
//
//            Admin admin = adminRepository.findById(adminId)
//                    .orElseThrow(() -> new RuntimeException("Admin not found"));
//
//            final Technician technician = new Technician();
//
//            technician.setName(name);
//            technician.setSurname(surname);
//            technician.setEmail(email);
//            technician.setPhoneNumber(phoneNumber);
//            technician.setPassword(passwordEncoder.encode(password));
//            technician.setCreatedDate(LocalDate.now());
//            log.info("Admin added: {}", admin.getEmail());
//
//            return technicianRepository.save(technician);
//
//        } catch (RuntimeException e) {
//            logger.error("add Technician failed", e);
//            throw e;
//        }
//    }


    @Override
    public List<Technician> getAllTechnicians() {
        return technicianRepository.findAll();
    }
}
