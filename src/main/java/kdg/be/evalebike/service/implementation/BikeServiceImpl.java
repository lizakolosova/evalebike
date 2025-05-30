package kdg.be.evalebike.service.implementation;

import kdg.be.evalebike.domain.Bike;
import kdg.be.evalebike.domain.BikeFunctionalCheck;
import kdg.be.evalebike.repository.BikeRepository;
import kdg.be.evalebike.service.BikeService;
import kdg.be.evalebike.service.CustomerService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@Transactional
public class BikeServiceImpl implements BikeService {

    private final BikeRepository bikeRepository;
    private final CustomerService customerService;

    public BikeServiceImpl(BikeRepository bikeRepository, CustomerService customerService){
        this.customerService=customerService;
        this.bikeRepository=bikeRepository;
    }


    @Override
    public Bike save(Bike bike, Integer customerId) {
        customerService.getByID(customerId).addBike(bike);
        return bikeRepository.save(bike);
    }

    @Override
    public List<Bike> getAllBikes() {
        return bikeRepository.findAll();
    }

    @Override
    public List<Bike> getBikesByCustomerId(Integer customerId) {
        return bikeRepository.selectByCustomerId(customerId).stream()
                .map(bike -> {
                    bike.getChecks().stream()
                            .max(Comparator.comparing(BikeFunctionalCheck::getCheckDate))
                            .ifPresent(latestCheck -> latestCheck.getComponentStatuses().size());
                    return bike;
                })
                .toList();
    }




    @Override
    public Set<String> getBrands(Integer customerId){
        return getBikesByCustomerId(customerId).stream().map(Bike::getBrand).collect(Collectors.toSet());
    }

    @Override
    public List<Bike> getBikesByTechnicianId(Integer technicianId) {
        return bikeRepository.selectByTechnicianId(technicianId);
    }

    @Override
    public Set<String> getMotorTypesByTechnicianId(Integer technicianId) {
        return getBikesByTechnicianId(technicianId).stream().map(Bike::getMotorType).collect(Collectors.toSet());
    }

    @Override
    public Set<String> getBrandsForTechnician(Integer technicianId){
        return getBikesByTechnicianId(technicianId).stream().map(Bike::getBrand).collect(Collectors.toSet());
    }
}
