package kdg.be.evalebike.service.implementation;

import jakarta.transaction.Transactional;
import kdg.be.evalebike.domain.Technician;
import kdg.be.evalebike.repository.TechnicianRepository;
import kdg.be.evalebike.service.TechnicianService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;


@Service
@Transactional
public class TechnicianServiceImpl implements TechnicianService {
    private final TechnicianRepository technicianRepository;
    private final Logger logger = LoggerFactory.getLogger(TechnicianServiceImpl.class);

    public TechnicianServiceImpl(TechnicianRepository technicianRepository) {
        this.technicianRepository = technicianRepository;
    }

    @Override
    public Technician addTechnician(Technician technician) {
        logger.info("add Technician");
        try{
            if(technician.getName() == null || technician.getName().isEmpty()){
                logger.info("technician name is empty");
                throw new RuntimeException();
            }
            return technicianRepository.save(technician);
    }catch(RuntimeException e){
        logger.error("add Technician failed");
        throw e;}
    }

    @Override
    public List<Technician> getAllTechnicians() {
        return technicianRepository.findAll();
    }
}
