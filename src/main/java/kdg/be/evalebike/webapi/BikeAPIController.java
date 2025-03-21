package kdg.be.evalebike.webapi;

import jakarta.validation.Valid;
import kdg.be.evalebike.domain.Bike;
import kdg.be.evalebike.service.BikeService;
import kdg.be.evalebike.service.CustomerService;
import kdg.be.evalebike.webapi.dto.bike.BikeAddedDTO;
import kdg.be.evalebike.webapi.dto.bike.BikeResponseDTO;
import kdg.be.evalebike.webapi.dto.bike.BikeMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/bikes")
public class BikeAPIController {

    private final BikeService bikeService;
    private final BikeMapper bikeMapper;
    private final CustomerService customerService;

    private static final Logger logger = LoggerFactory.getLogger(BikeAPIController.class);

    public BikeAPIController(BikeService bikeService, BikeMapper bikeMapper, CustomerService customerService) {
        this.bikeService = bikeService;
        this.bikeMapper = bikeMapper;
        this.customerService=customerService;
    }

    @PostMapping
    @Transactional
    public ResponseEntity<BikeResponseDTO> addBike(@Valid @RequestBody BikeAddedDTO bikeAddedDTO) {
        logger.info("Adding bike {}", bikeAddedDTO);
        Bike bike = bikeMapper.toEntity(bikeAddedDTO);
        Bike savedBike = bikeService.save(bike);
        System.out.println("SAVEDBIKE: " + savedBike);
        BikeResponseDTO responseDTO = bikeMapper.toDto(savedBike);
        customerService.getByID(bikeAddedDTO.customerId()).addBike(bike);
        return ResponseEntity.status(HttpStatus.CREATED).body(responseDTO);
    }
}
