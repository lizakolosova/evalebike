package kdg.be.evalebike.service.implementation;

import jakarta.transaction.Transactional;
import kdg.be.evalebike.domain.Technician;
import kdg.be.evalebike.repository.TechnicianRepository;
import kdg.be.evalebike.service.TechnicianService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDate;


@Service
@Transactional
public class TechnicianServiceImpl implements TechnicianService {
    private final TechnicianRepository technicianRepository;
    private final BCryptPasswordEncoder passwordEncoder;
    private final Logger logger = LoggerFactory.getLogger(TechnicianServiceImpl.class);

    public TechnicianServiceImpl(TechnicianRepository technicianRepository, BCryptPasswordEncoder passwordEncoder) {
        this.technicianRepository = technicianRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public Technician technicianRegister(Technician technician) {
        // Check if email is already registered
        if (technicianRepository.findByEmail(technician.getEmail()).isPresent()) {
            throw new IllegalArgumentException("Email already in use");
        }

        // Hash password
        technician.setPassword(passwordEncoder.encode(technician.getPassword()));

        // Set created date
        technician.setCreatedDate(LocalDate.now());

        // Save the technician
        return technicianRepository.save(technician);
    }
}
