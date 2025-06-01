package kdg.be.evalebike.service.implementation;

import jakarta.transaction.Transactional;
import kdg.be.evalebike.domain.Admin;
import kdg.be.evalebike.domain.Location;
import kdg.be.evalebike.repository.AdminRepository;
import kdg.be.evalebike.repository.LocationRepository;
import kdg.be.evalebike.service.LocationService;
import org.springframework.stereotype.Service;

import java.util.List;


@Service
@Transactional
public class LocationServiceImpl implements LocationService {

    private final AdminRepository adminRepository;
    private final LocationRepository locationRepository;

    public LocationServiceImpl(LocationRepository locationRepository, AdminRepository adminRepository) {
        this.locationRepository = locationRepository;
        this.adminRepository = adminRepository;
    }

    @Override
    public Location add(String shopName, String address, String zipcode, String city, int adminId) {
        Location location = new Location();
        location.setShopName(shopName);
        location.setAddress(address);
        location.setZipcode(zipcode);
        location.setCity(city);
        Admin admin = adminRepository.findById(adminId).orElseThrow();
        location.setAdmin(admin);
        return locationRepository.save(location);
    }
    @Override
    public List<Location> findAll(){
        return locationRepository.findAll();
    }
}
