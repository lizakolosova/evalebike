package kdg.be.evalebike.service;

import kdg.be.evalebike.domain.Bike;
import kdg.be.evalebike.domain.Customer;

import java.util.List;

public interface BikeService {

    Bike save(Bike customer, Integer customerId);
    List<Bike> getBikesFromUser(Customer customer);
    List<Bike> getAllBikes();
    List<Bike> getBikesByCustomerId(Integer customerId);
    List<String> getBikeMotorTypes();
    List<String> getBikeBrands();
}
