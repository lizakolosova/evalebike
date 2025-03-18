package kdg.be.evalebike.webapi;


import jakarta.validation.Valid;
import kdg.be.evalebike.domain.Technician;
import kdg.be.evalebike.service.TechnicianService;
import kdg.be.evalebike.webapi.dto.technician.TechnicianAddedDTO;
import kdg.be.evalebike.webapi.dto.technician.TechnicianMapper;
import kdg.be.evalebike.webapi.dto.technician.TechnicianResponseDTO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/technician")
public class TechnicianApiController {
    private final TechnicianService technicianService;
    private final TechnicianMapper technicianMapper;
    private Logger logger = LoggerFactory.getLogger(TechnicianApiController.class);

    public TechnicianApiController(TechnicianService technicianService, TechnicianMapper technicianMapper) {
        this.technicianService = technicianService;
        this.technicianMapper = technicianMapper;
    }


    @PostMapping()
    public ResponseEntity<TechnicianResponseDTO> technicianSignUp(@Valid @RequestBody TechnicianAddedDTO technicianDTO) {
        Technician technician = technicianMapper.toEntity(technicianDTO); // Convert DTO to Entity
        Technician savedTechnician = technicianService.technicianRegister(technician); // Save Technician
        TechnicianResponseDTO responseDTO = technicianMapper.toDto(savedTechnician); // Convert Entity to Response DTO

        // Debug logging
        logger.info("Technician saved: {}", responseDTO);

        return ResponseEntity.status(HttpStatus.CREATED).body(responseDTO);
    }

}
