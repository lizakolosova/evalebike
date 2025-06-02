package kdg.be.evalebike.service;

import kdg.be.evalebike.domain.Bike;
import kdg.be.evalebike.domain.Customer;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

public interface BikeService {

    Bike save(Bike customer, Integer customerId);
    List<Bike> getAllBikes();
    List<Bike> getBikesByCustomerId(Integer customerId);
    Set<String> getBrands(Integer customerId);
    List<Bike> getBikesByTechnicianId(Integer customerId);
    Set<String> getMotorTypesByTechnicianId(Integer technicianId);
    Set<String> getBrandsForTechnician(Integer customerId);

    Bike updateBike(Bike update);
    Bike findByID(Integer id);
}
