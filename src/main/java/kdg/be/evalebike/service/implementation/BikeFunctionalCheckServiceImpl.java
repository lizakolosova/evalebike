package kdg.be.evalebike.service.implementation;

import jakarta.transaction.Transactional;
import kdg.be.evalebike.domain.BikeFunctionalCheck;
import kdg.be.evalebike.repository.BikeFunctionalCheckRepository;
import kdg.be.evalebike.service.BikeFunctionalCheckService;
import org.springframework.stereotype.Service;

@Service
@Transactional
public class BikeFunctionalCheckServiceImpl implements BikeFunctionalCheckService {

    private final BikeFunctionalCheckRepository bikeFunctionalCheckRepository;

    public BikeFunctionalCheckServiceImpl(BikeFunctionalCheckRepository bikeFunctionalCheckRepository) {
        this.bikeFunctionalCheckRepository = bikeFunctionalCheckRepository;
    }

    public BikeFunctionalCheck createCheck(BikeFunctionalCheck check) {
        return bikeFunctionalCheckRepository.save(check);
    }
}

