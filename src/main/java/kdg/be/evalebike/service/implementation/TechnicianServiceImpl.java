package kdg.be.evalebike.service.implementation;

import kdg.be.evalebike.domain.Technician;
import kdg.be.evalebike.repository.TechnicianRepository;
import kdg.be.evalebike.service.TechnicianService;

public class TechnicianServiceImpl implements TechnicianService {
    private final TechnicianRepository technicianRepository;

    public TechnicianServiceImpl(TechnicianRepository technicianRepository) {
        this.technicianRepository = technicianRepository;
    }

    @Override
    public Technician addTechnician(Technician technician) {
            return technicianRepository.save(technician);
    }
}
