package kdg.be.evalebike.service.implementation;

import jakarta.persistence.EntityNotFoundException;
import kdg.be.evalebike.domain.Bike;
import kdg.be.evalebike.domain.BikeFunctionalCheck;
import kdg.be.evalebike.repository.BikeFunctionalCheckRepository;
import kdg.be.evalebike.repository.BikeRepository;
import kdg.be.evalebike.service.BikeService;
import kdg.be.evalebike.service.CustomerService;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.awt.print.Pageable;
import java.util.Comparator;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@Transactional
public class BikeServiceImpl implements BikeService {

    private final BikeRepository bikeRepository;
    private final CustomerService customerService;
    private final BikeFunctionalCheckRepository bikeFunctionalCheckRepository;

    public BikeServiceImpl(BikeRepository bikeRepository, CustomerService customerService, BikeFunctionalCheckRepository bikeFunctionalCheckRepository) {
        this.bikeRepository = bikeRepository;
        this.customerService = customerService;
        this.bikeFunctionalCheckRepository = bikeFunctionalCheckRepository;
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
    public List<Bike> getBikesByCustomerId(Integer technicianId) {
        return bikeRepository.findByCustomerId(technicianId);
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

    @Override
    public Bike updateBike(Bike bikeToUpdate) {
        // Get the existing bike to preserve customer relationship and other fields
        Bike existingBike = findByID(bikeToUpdate.getId());
        if (existingBike == null) {
            throw new EntityNotFoundException("Bike not found with id: " + bikeToUpdate.getId());
        }
        existingBike.setBrand(bikeToUpdate.getBrand());
        existingBike.setMotorType(bikeToUpdate.getMotorType());
        existingBike.setDescription(bikeToUpdate.getDescription());
        existingBike.setBatteryCapacity(bikeToUpdate.getBatteryCapacity());
        existingBike.setMaxSupport(bikeToUpdate.getMaxSupport());
        existingBike.setEnginePowerMax(bikeToUpdate.getEnginePowerMax());
        existingBike.setEnginePowerNominal(bikeToUpdate.getEnginePowerNominal());
        existingBike.setEngineTorque(bikeToUpdate.getEngineTorque());
        existingBike.setVibrMin(bikeToUpdate.getVibrMin());
        existingBike.setVibrMax(bikeToUpdate.getVibrMax());

        return bikeRepository.save(existingBike);
    }

    public Bike findByID(Integer id) {
        return bikeRepository.findByIdWithCollections(id).orElse(null);
    }
}
