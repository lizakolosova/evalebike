package kdg.be.evalebike.webapi;

import jakarta.transaction.Transactional;
import kdg.be.evalebike.domain.Bench;
import kdg.be.evalebike.service.BenchService;
import kdg.be.evalebike.webapi.dto.bench.BenchDTO;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/benches")
public class BenchApiController {

    private final BenchService benchService;

    public BenchApiController(BenchService benchService) {
        this.benchService = benchService;
    }

    /*@GetMapping("/get-bench")
    @Transactional
    public ResponseEntity<Bench> getAvailableBench() {
        System.out.println("CALEED");
        Bench bench = benchService.getAvailableBench();
        if (bench == null) {
            System.out.println("damn");
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(null);
        }
        return ResponseEntity.ok(bench);
    }*/

    @GetMapping("/get-available-benches")
    public ResponseEntity<List<BenchDTO>> getAvailableBenches() {
        List<BenchDTO> availableBenches = benchService.getAvailableBenchDTOs(); // Fetch available benches as DTOs
        if (availableBenches.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NO_CONTENT).body(availableBenches);
        }
        return ResponseEntity.ok(availableBenches);
    }


    @GetMapping("/get-bench")
    public ResponseEntity<BenchDTO> getAvailableBench() {
        BenchDTO availableBench = benchService.getAvailableBenchDTO();
        if (availableBench == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
        return ResponseEntity.ok(availableBench);
    }

    @PostMapping("/occupy-bench")
    public ResponseEntity<BenchDTO> occupyBench(@RequestBody BenchDTO benchDTO) {
        BenchDTO occupiedBench = benchService.occupyBench(benchDTO.getId());
        if (occupiedBench == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
        return ResponseEntity.ok(occupiedBench);
    }

    @Transactional
    @PostMapping("/release-bench/{id}")
    public ResponseEntity<String> releaseBench(@PathVariable Long id) {
        boolean resp = benchService.releaseBench(id);
        if (!resp) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Bench not found.");
        }
        return ResponseEntity.ok("Bench removed!");
    }

}
