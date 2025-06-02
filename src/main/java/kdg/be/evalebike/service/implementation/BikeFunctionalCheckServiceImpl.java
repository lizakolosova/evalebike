package kdg.be.evalebike.service.implementation;

import jakarta.transaction.Transactional;
import kdg.be.evalebike.domain.BikeComponent;
import kdg.be.evalebike.domain.BikeComponentStatus;
import kdg.be.evalebike.domain.BikeFunctionalCheck;
import kdg.be.evalebike.domain.FunctionalStatus;
import kdg.be.evalebike.repository.BikeComponentStatusRepository;
import kdg.be.evalebike.repository.BikeFunctionalCheckRepository;
import kdg.be.evalebike.service.BikeFunctionalCheckService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
@Transactional
@Slf4j
public class BikeFunctionalCheckServiceImpl implements BikeFunctionalCheckService {

    private final BikeFunctionalCheckRepository bikeFunctionalCheckRepository;
    private final BikeComponentStatusRepository componentStatusRepository;

    public BikeFunctionalCheckServiceImpl(BikeFunctionalCheckRepository bikeFunctionalCheckRepository, BikeComponentStatusRepository componentStatusRepository) {
        this.bikeFunctionalCheckRepository = bikeFunctionalCheckRepository;
        this.componentStatusRepository = componentStatusRepository;
    }

    @Override
    public BikeFunctionalCheck createCheck(BikeFunctionalCheck check, Map<BikeComponent, FunctionalStatus> componentStatuses) {
        BikeFunctionalCheck savedCheck = bikeFunctionalCheckRepository.save(check);

        List<BikeComponentStatus> statuses = componentStatuses.entrySet().stream()
                .map(entry -> {
                    BikeComponentStatus status = new BikeComponentStatus();
                    status.setCheck(savedCheck);
                    status.setComponent(entry.getKey());
                    status.setStatus(entry.getValue());
                    return status;
                })
                .toList();

        componentStatusRepository.saveAll(statuses);

        return savedCheck;
    }

    @Override
    public BikeFunctionalCheck findLatestCheck(int bikeId) {
        BikeFunctionalCheck check = bikeFunctionalCheckRepository.findLatestCheckWithComponentStatuses(bikeId);
        log.info("findLatestCheck({}): {}", bikeId, check);
        if (check != null) {
            log.info("Component statuses size: {}",
                    check.getComponentStatuses() != null ? check.getComponentStatuses().size() : "null");
            if (check.getComponentStatuses() != null) {
                check.getComponentStatuses().forEach(cs ->
                        log.info("Component: {}, Status: {}", cs.getComponent(), cs.getStatus()));
            }
        }
        return check;
    }
}

