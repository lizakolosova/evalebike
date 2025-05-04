package kdg.be.evalebike.service.implementation;

import jakarta.transaction.Transactional;
import kdg.be.evalebike.domain.Admin;
import kdg.be.evalebike.domain.Customer;
import kdg.be.evalebike.domain.Technician;
import kdg.be.evalebike.repository.AdminRepository;
import kdg.be.evalebike.repository.TechnicianRepository;
import kdg.be.evalebike.service.TechnicianService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;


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

    @Override
    public Technician patch(final Integer technicianId, final String email, final String name, final String surname, final String phoneNumber){
        final Technician technician = technicianRepository.getById(technicianId);
        if (email != null && !email.isEmpty()) {
            technician.setEmail(email);
        }
        if (name != null && !name.isEmpty()) {
            technician.setName(name);
        }
        if (surname != null && !surname.isEmpty()) {
            technician.setSurname(surname);
        }
        if (phoneNumber != null && !phoneNumber.isEmpty()) {
            technician.setPhoneNumber(phoneNumber);
        }
        return technician;
    }

    @Override
    public void remove(int id) {
        technicianRepository.deleteById(id);
    }


    @Override
    public List<Technician> getAllTechnicians() {
        return technicianRepository.findAll();
    }
}
