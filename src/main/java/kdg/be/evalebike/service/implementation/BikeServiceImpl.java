package kdg.be.evalebike.service.implementation;

import kdg.be.evalebike.domain.Bike;
import kdg.be.evalebike.domain.Customer;
import kdg.be.evalebike.repository.BikeRepository;
import kdg.be.evalebike.repository.TechnicianRepository;
import kdg.be.evalebike.service.BikeService;
import kdg.be.evalebike.service.CustomerService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class BikeServiceImpl implements BikeService {

    private final BikeRepository bikeRepository;
    private final CustomerService customerService;
    private final TechnicianRepository technicianRepository;

    public BikeServiceImpl(BikeRepository bikeRepository, CustomerService customerService, TechnicianRepository technicianRepository) {
        this.bikeRepository = bikeRepository;
        this.customerService = customerService;
        this.technicianRepository = technicianRepository;
    }

    @Override
    public Bike save(Bike bike, Integer customerId) {
        customerService.getByID(customerId).addBike(bike);
        return bikeRepository.save(bike);
    }

    @Override
    public List<Bike> getBikesFromUser(Customer customer) {
        return bikeRepository.findByCustomer(customer);
    }

    @Override
    public List<Bike> getAllBikes() {
        return bikeRepository.findAll();
    }

    @Override
    public List<Bike> getBikesByCustomerId(Integer customerId) {
        return bikeRepository.selectByCustomerId(customerId);
    }

    @Override
    public List<String> getBikeMotorTypes() {
        return bikeRepository.findMotorTypeByLocationId();
    }
    @Override
    public List<String> getBikeBrands() {
        return bikeRepository.findBrandByLocationId();
    }

}
