package kdg.be.evalebike.webapi;

import jakarta.persistence.EntityNotFoundException;
import kdg.be.evalebike.domain.Bike;
import kdg.be.evalebike.domain.BikeFunctionalCheck;
import kdg.be.evalebike.repository.BikeRepository;
import kdg.be.evalebike.service.BikeFunctionalCheckService;
import kdg.be.evalebike.webapi.dto.bike.FunctionalCheckMapper;
import kdg.be.evalebike.webapi.dto.bike.FunctionalCheckRequestDTO;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;


@RestController
@RequestMapping("/api/checks")
public class BikeFunctionalCheckApiController {

    private final BikeRepository bikeRepository;
    private final BikeFunctionalCheckService checkService;

    public BikeFunctionalCheckApiController(BikeRepository bikeRepository, BikeFunctionalCheckService checkService) {
        this.bikeRepository = bikeRepository;
        this.checkService = checkService;
    }

    @PostMapping
    public ResponseEntity<String> createCheck(@RequestBody FunctionalCheckRequestDTO request) {
        Bike bike = bikeRepository.findById(request.bikeId())
                .orElseThrow(() -> new EntityNotFoundException("Bike not found"));

        BikeFunctionalCheck check = FunctionalCheckMapper.fromDto(request, bike);

        BikeFunctionalCheck saved = checkService.createCheck(check, request.componentStatuses());

        return ResponseEntity.ok("Check saved with ID: " + saved.getId());
    }
}

