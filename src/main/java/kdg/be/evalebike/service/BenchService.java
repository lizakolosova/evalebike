package kdg.be.evalebike.service;

import kdg.be.evalebike.domain.Bench;
import kdg.be.evalebike.domain.Bike;
import kdg.be.evalebike.webapi.dto.bench.BenchDTO;

import java.util.List;

public interface BenchService {
    Bench getAvailableBench();
    List<Bench> getAvailableBenches();
    Bench occupyBench(Integer benchId);
    boolean releaseBench(Integer id);
    Bench save(Bench bench);
    List<Bench> findByAdmin(Long adminId);
    List<Bench> findByAdminAndStatus(Long adminId, boolean isActive);

}
