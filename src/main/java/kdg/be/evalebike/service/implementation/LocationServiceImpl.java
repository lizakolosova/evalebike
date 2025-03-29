package kdg.be.evalebike.service.implementation;

import jakarta.transaction.Transactional;
import kdg.be.evalebike.domain.Admin;
import kdg.be.evalebike.domain.AdminLocation;
import kdg.be.evalebike.domain.Location;
import kdg.be.evalebike.repository.AdminLocationRepository;
import kdg.be.evalebike.repository.AdminRepository;
import kdg.be.evalebike.repository.LocationRepository;
import kdg.be.evalebike.service.LocationService;
import org.springframework.stereotype.Service;


@Service
@Transactional
public class LocationServiceImpl implements LocationService {

    private final AdminRepository adminRepository;
    private final LocationRepository locationRepository;
    private final AdminLocationRepository adminLocationRepository;

    public LocationServiceImpl(AdminLocationRepository adminLocationRepository, LocationRepository locationRepository, AdminRepository adminRepository) {
        this.adminLocationRepository = adminLocationRepository;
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
        AdminLocation adminLocation = new AdminLocation();
        adminLocation.setAdmin(admin);
        adminLocation.setLocation(location);
        adminLocationRepository.save(adminLocation);
        return locationRepository.save(location);
    }
}
