package kdg.be.evalebike.service.implementation;

import jakarta.transaction.Transactional;
import kdg.be.evalebike.domain.Bench;
import kdg.be.evalebike.domain.Location;
import kdg.be.evalebike.repository.BenchRepository;
import kdg.be.evalebike.service.BenchService;
import kdg.be.evalebike.webapi.dto.bench.BenchDTO;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@Transactional
public class BenchServiceImpl implements BenchService {

    private final BenchRepository repository;

    public BenchServiceImpl(BenchRepository repository) {
        this.repository = repository;
    }

    /*@Override
    @Transactional
    public Bench getAvailableBench() {
        List<Bench> available = repository.searchByStatus(false);
        return available.isEmpty() ? null : available.get(0);
    }*/
    @Override
    @Transactional
    public Bench getAvailableBench() {
        List<Bench> benches = repository.findAvailableBench();
        return benches.isEmpty() ? null : benches.get(0);
    }

    @Override
    @Transactional
    public Bench occupyBench() {
        List<Bench> av = repository.findAvailableBench();

        if (!av.isEmpty()) {
            Bench available = av.get(0);
            available.setActive(true);

            return repository.save(available);
        }
        return null;
    }

    @Override
    @Transactional
    public BenchDTO getAvailableBenchDTO() {
        List<Bench> availableBenches = repository.findAvailableBench();
        if (!availableBenches.isEmpty()) {
            Bench availableBench = availableBenches.get(0);
            return convertToDTO(availableBench);
        }
        return null;
    }

    @Override
    public List<BenchDTO> getAvailableBenchDTOs() {
        List<Bench> availableBenches = repository.findAvailableBench();
        return availableBenches.stream()
                .map(this::convertToDTO) // Convert each Bench to a BenchDTO
                .collect(Collectors.toList());
    }


    @Override
    @Transactional
    public BenchDTO occupyBench(Integer benchId) {
        List<Bench> availableBenches = repository.findAvailableBench();
        if (!availableBenches.isEmpty()) {
            for(Bench ava : availableBenches) {
                if (ava.getId().equals(benchId)) {
                    ava.setActive(true);
                    repository.save(ava);
                    return convertToDTO(ava);
                }
            }
        }
        return null;
    }

    private BenchDTO convertToDTO(Bench be) {
        Location location = be.getLocation();
        String locationCity = location != null ? location.getCity() : "?";
        return new BenchDTO(be.getId(), be.isActive(), locationCity);
    }

    @Override
    @Transactional
    public boolean releaseBench(Long id) {
        Bench bench = repository.findById(id).orElse(null);
        if (bench != null) {
            bench.setActive(false);
            repository.save(bench);
            return true;
        }
        return false;
    }


    @Override
    public Bench save(Bench bench) {
        return repository.save(bench);
    }
}