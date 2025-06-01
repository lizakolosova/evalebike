package kdg.be.evalebike.service;

import kdg.be.evalebike.domain.Location;
import org.springframework.http.HttpStatus;

import java.util.List;

public interface LocationService {
    Location add(String shopName, String address, String zipcode, String city, int adminId);
    List<Location> findAll();
}