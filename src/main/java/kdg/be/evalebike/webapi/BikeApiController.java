package kdg.be.evalebike.webapi;

import jakarta.validation.Valid;
import kdg.be.evalebike.domain.Bike;
import kdg.be.evalebike.service.BikeService;
import kdg.be.evalebike.webapi.dto.bike.BikeAddedDTO;
import kdg.be.evalebike.webapi.dto.bike.BikeResponseDTO;
import kdg.be.evalebike.webapi.dto.bike.BikeMapper;
import kdg.be.evalebike.webapi.dto.bike.BikeUpdateDTO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/bikes")
public class BikeApiController {

    private final BikeService bikeService;
    private final BikeMapper bikeMapper;

    private static final Logger logger = LoggerFactory.getLogger(BikeApiController.class);

    public BikeApiController(BikeService bikeService, BikeMapper bikeMapper) {
        this.bikeService = bikeService;
        this.bikeMapper = bikeMapper;
    }

    @PostMapping
    public ResponseEntity<BikeResponseDTO> addBike(@Valid @RequestBody BikeAddedDTO bikeAddedDTO) {
        logger.info("Adding bike {}", bikeAddedDTO);
        Bike bike = bikeMapper.toEntity(bikeAddedDTO);
        Bike savedBike = bikeService.save(bike, bikeAddedDTO.customerId());
        logger.info("Saved bike: {}", savedBike);
        BikeResponseDTO responseDTO = bikeMapper.toDto(savedBike);
        return ResponseEntity.status(HttpStatus.CREATED).body(responseDTO);
    }

    @PatchMapping("/{id}")
    public ResponseEntity<BikeResponseDTO> updateBike(
            @PathVariable Integer id,
            @Valid @RequestBody BikeUpdateDTO bikeUpdateDTO) {

        logger.info("Updating bike with id: {} with data: {}", id, bikeUpdateDTO);

        try {
            Bike existingBike = bikeService.findByID(id);
            if (existingBike == null) {
                logger.warn("Bike with id {} not found", id);
                return ResponseEntity.notFound().build();
            }

            Bike bikeToUpdate = bikeMapper.toEntityForUpdate(bikeUpdateDTO);
            bikeToUpdate.setId(id);

            Bike updatedBike = bikeService.updateBike(bikeToUpdate);
            logger.info("Successfully updated bike: {}", updatedBike);

            BikeResponseDTO responseDTO = bikeMapper.toDto(updatedBike);
            return ResponseEntity.ok(responseDTO);

        } catch (Exception e) {
            logger.error("Error updating bike with id {}: {}", id, e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }


    @PatchMapping("/visuals/update/{id}")
    public ResponseEntity<Void> updateVisualInspection(
            @PathVariable("id") Integer bikeId,
            @RequestBody Map<String, Integer> inspectionData) {
        try {
            Bike bike = bikeService.findByID(bikeId);
            if (bike != null) {
                // Update the inspectionResults map
                if (bike.getInspectionResults() == null) {
                    bike.setInspectionResults(new java.util.HashMap<>());
                }
                bike.getInspectionResults().put("lightning", inspectionData.get("lightning"));
                bike.getInspectionResults().put("brake", inspectionData.get("brake"));
                bike.getInspectionResults().put("tireQuality", inspectionData.get("tireQuality"));

                bikeService.save(bike, bike.getCustomer().getId());

                return new ResponseEntity<>(HttpStatus.NO_CONTENT); // Changed from HttpStatus.OK to HttpStatus.NO_CONTENT
            } else {
                return new ResponseEntity<>(HttpStatus.NOT_FOUND);
            }
        } catch (Exception e) {
            logger.error("Error updating visual inspection for bike {}: {}", bikeId, e.getMessage(), e);
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

}
