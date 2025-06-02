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
    List<Bench> findByAdmin(int adminId);
    List<Bench> findByAdminAndStatus(int adminId, boolean isActive);
    int getActiveBenches();
    int getTotalBenches();
    List<Bench> searchBenches(Boolean status);
    List<Bench> searchBenchesByAdmin(int adminId, Boolean status);
    Bench add(int locationId);
}
