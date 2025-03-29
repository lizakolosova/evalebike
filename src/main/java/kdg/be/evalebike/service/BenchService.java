package kdg.be.evalebike.service;

import kdg.be.evalebike.domain.Bench;
import kdg.be.evalebike.domain.Bike;
import kdg.be.evalebike.webapi.dto.bench.BenchDTO;

import java.util.List;

public interface BenchService {

    Bench getAvailableBench();

    Bench occupyBench();

    BenchDTO getAvailableBenchDTO();
    List<BenchDTO> getAvailableBenchDTOs();
    BenchDTO occupyBench(Integer benchId);

    boolean releaseBench(Long id);

    Bench save(Bench bench);

}
