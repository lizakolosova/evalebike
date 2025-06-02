package kdg.be.evalebike.service.implementation;

import jakarta.transaction.Transactional;
import kdg.be.evalebike.domain.Bench;
import kdg.be.evalebike.domain.Location;
import kdg.be.evalebike.exception.BenchAlreadyOccupiedException;
import kdg.be.evalebike.exception.NotFoundException;
import kdg.be.evalebike.repository.BenchRepository;
import kdg.be.evalebike.repository.LocationRepository;
import kdg.be.evalebike.service.BenchService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@Transactional
public class BenchServiceImpl implements BenchService {

    private final BenchRepository benchRepository;

    private final LocationRepository locationRepository;

    public BenchServiceImpl(BenchRepository benchRepository, LocationRepository locationRepository) {
        this.benchRepository = benchRepository;
        this.locationRepository = locationRepository;
    }

    @Override
    public Bench getAvailableBench() {
        List<Bench> availableBenches = benchRepository.findAvailableBench();
        return availableBenches.isEmpty() ? null : availableBenches.get(0);
    }

    @Override
    public List<Bench> getAvailableBenches() {
        return benchRepository.findAvailableBench();
    }

    @Override
    public Bench occupyBench(Integer benchId) {
        Bench bench = benchRepository.findById(benchId)
                .orElseThrow(() -> new NotFoundException("Bench not found"));
        if (bench.isActive()) {
            throw new BenchAlreadyOccupiedException("Bench is already occupied");
        }
        bench.setActive(true);
        return benchRepository.save(bench);
    }


    @Override
    public boolean releaseBench(Integer id) {
        Bench bench = benchRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Bench not found"));
        if (!bench.isActive()) {

            return false;
        }
        bench.setActive(false);
        benchRepository.save(bench);
        return true;
    }


    @Override
    public Bench save(Bench bench) {
        return benchRepository.save(bench);
    }

    @Override
    public List<Bench> findByAdmin(int adminId) {
        return benchRepository.findByAdminId(adminId);
    }

    @Override
    public List<Bench> findByAdminAndStatus(int adminId, boolean isActive) {
        return benchRepository.findByAdminIdAndIsActive(adminId, isActive);
    }

    @Override
    public int getActiveBenches(){
        return benchRepository.countActiveBenches();
    }

    @Override
    public int getTotalBenches(){
        return benchRepository.countTotalBenches();
    }

    @Override
    public List<Bench> searchBenches(Boolean status) {
        return benchRepository.searchByStatus(status);
    }

    @Override
    public List<Bench> searchBenchesByAdmin(int adminId, Boolean status) {
        if (status == null) {
            return benchRepository.findByAdminId(adminId);
        } else {
            return benchRepository.findByAdminIdAndIsActive(adminId, status);
        }
    }

    @Override
    public Bench add(int locationId) {
        Bench bench = new Bench();
        bench.setActive(false);
        Location location = locationRepository.findById(locationId).orElseThrow(NullPointerException::new);
        bench.setLocation(location);
        return benchRepository.save(bench);
    }
}