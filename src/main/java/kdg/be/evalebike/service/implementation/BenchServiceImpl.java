package kdg.be.evalebike.service.implementation;

import jakarta.transaction.Transactional;
import kdg.be.evalebike.domain.Bench;
import kdg.be.evalebike.domain.Location;
import kdg.be.evalebike.repository.BenchRepository;
import kdg.be.evalebike.service.BenchService;
import kdg.be.evalebike.webapi.dto.bench.BenchDTO;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class BenchServiceImpl implements BenchService {

    private final BenchRepository repository;

    public BenchServiceImpl(BenchRepository repository) {
        this.repository = repository;
    }

    @Override
    public Bench getAvailableBench() {
        List<Bench> availableBenches = repository.findAvailableBench();
        return availableBenches.isEmpty() ? null : availableBenches.getFirst();
    }

    @Override
    public List<Bench> getAvailableBenches() {
        return repository.findAvailableBench();
    }

    @Override
    public Bench occupyBench(Integer benchId) {
        return repository.findAvailableBench().stream()
                .filter(b -> b.getId().equals(benchId))
                .findFirst()
                .map(bench -> {
                    bench.setActive(true);
                    return repository.save(bench);
                })
                .orElse(null);
    }

    @Override
    public boolean releaseBench(Long id) {
        return repository.findById(id)
                .map(bench -> {
                    repository.delete(bench);
                    return true;
                })
                .orElse(false);
    }


    @Override
    public Bench save(Bench bench) {
        return repository.save(bench);
    }
}