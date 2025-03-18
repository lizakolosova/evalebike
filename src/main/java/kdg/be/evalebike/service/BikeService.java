package kdg.be.evalebike.service;

import kdg.be.evalebike.domain.Bike;
import kdg.be.evalebike.domain.Customer;

import java.util.List;

public interface BikeService {

    List<Bike> getBikesFromUser(Customer customer);
    List<Bike> getAllBikes();

}
