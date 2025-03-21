package kdg.be.evalebike.service.implementation;

import kdg.be.evalebike.domain.Bike;
import kdg.be.evalebike.domain.Customer;
import kdg.be.evalebike.repository.BikeRepository;
import kdg.be.evalebike.service.BikeService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class BikeServiceImpl implements BikeService {

    private final BikeRepository bikeRepository;

    public BikeServiceImpl(BikeRepository bikeRepository){
        this.bikeRepository=bikeRepository;
    }


    @Override
    public Bike save(Bike bike) {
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
}
