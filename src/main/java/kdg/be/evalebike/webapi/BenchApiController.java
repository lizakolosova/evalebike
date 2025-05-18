package kdg.be.evalebike.webapi;

import kdg.be.evalebike.domain.Bench;
import kdg.be.evalebike.service.BenchService;
import kdg.be.evalebike.webapi.dto.bench.BenchDTO;
import kdg.be.evalebike.webapi.dto.bench.BenchMapper;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/benches")
public class BenchApiController {

    private final BenchService benchService;

    private final BenchMapper benchMapper;

    public BenchApiController(BenchService benchService, BenchMapper benchMapper) {
        this.benchService = benchService;
        this.benchMapper = benchMapper;
    }

    @GetMapping("/get-available-benches")
    public ResponseEntity<List<BenchDTO>> getAvailableBenches() {
        List<Bench> availableBenches = benchService.getAvailableBenches();
        if (availableBenches.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
        return ResponseEntity.ok(availableBenches.stream()
                .map(benchMapper::toBenchDto)
                .collect(Collectors.toList()));
    }


    @GetMapping("/get-bench")
    public ResponseEntity<BenchDTO> getAvailableBench() {
        Bench availableBench = benchService.getAvailableBench();
        if (availableBench == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
        return ResponseEntity.ok(benchMapper.toBenchDto(availableBench));
    }

    @PostMapping("/occupy-bench")
    public ResponseEntity<BenchDTO> occupyBench(@RequestBody BenchDTO benchDTO) {
        Bench occupiedBench = benchService.occupyBench(benchDTO.id());
        if (occupiedBench == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
        return ResponseEntity.ok(benchMapper.toBenchDto(occupiedBench));
    }

    @PostMapping("/release-bench/{id}")
    public ResponseEntity<String> releaseBench(@PathVariable Integer id) {
        boolean resp = benchService.releaseBench(id);
        if (!resp) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Bench not found.");
        }
        return ResponseEntity.ok("Bench removed!");
    }
}
