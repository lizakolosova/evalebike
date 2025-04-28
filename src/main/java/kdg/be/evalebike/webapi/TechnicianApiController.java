package kdg.be.evalebike.webapi;


import jakarta.validation.Valid;
import kdg.be.evalebike.domain.*;
import kdg.be.evalebike.exception.NotFoundException;
import kdg.be.evalebike.security.CustomUserDetails;
import kdg.be.evalebike.service.TechnicianService;
import kdg.be.evalebike.webapi.dto.customer.CustomerPatchDTO;
import kdg.be.evalebike.webapi.dto.customer.CustomerResponseDTO;
import kdg.be.evalebike.webapi.dto.technician.TechnicianAddedDTO;
import kdg.be.evalebike.webapi.dto.technician.TechnicianMapper;
import kdg.be.evalebike.webapi.dto.technician.TechnicianPatchDTO;
import kdg.be.evalebike.webapi.dto.technician.TechnicianResponseDTO;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/technicians")
public class TechnicianApiController {
    private final TechnicianService technicianService;
    private final TechnicianMapper technicianMapper;

    public TechnicianApiController(TechnicianService technicianService, TechnicianMapper technicianMapper) {
        this.technicianService = technicianService;
        this.technicianMapper = technicianMapper;
    }

    @PostMapping()
    public ResponseEntity<TechnicianResponseDTO> technicianRegister(@Valid @RequestBody TechnicianAddedDTO technicianDTO,
                                                                    Authentication authentication) {
        // // Get the current user's details from authentication

        // Get current user details from the authentication object
        CustomUserDetails customUserDetails = (CustomUserDetails) authentication.getPrincipal();
        // Retrieve the actual User object (Admin, SuperAdmin, etc.)
        Object currentUser = customUserDetails.getUser();

        UserStatus status;

        Technician technician = technicianMapper.toEntity(technicianDTO); // Convert DTO to Entity
        if (currentUser instanceof SuperAdmin) {
            status = UserStatus.APPROVED; // SuperAdmin adds Admin -> APPROVED
        } else if (currentUser instanceof Technician) {
            status = UserStatus.PENDING;
        } else {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Unauthorized user type");
        }

        technician.setStatus(status);
        Technician savedTechnician = technicianService.addTechnician(technician); // Save Technician
        TechnicianResponseDTO responseDTO = technicianMapper.toDto(savedTechnician); // Convert Entity to Response DTO
        return ResponseEntity.status(HttpStatus.CREATED).body(responseDTO);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> remove(
            @PathVariable("id") final Integer id) {
        try {
            technicianService.remove(id);
            return ResponseEntity.noContent().build();
        } catch (NotFoundException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @PatchMapping("/{id}")
    public ResponseEntity<TechnicianResponseDTO> patch(@PathVariable("id") final Integer id,
                                                       @RequestBody @Valid final TechnicianPatchDTO patchTechnicianDto, BindingResult bindingResult) {
        if (bindingResult.hasErrors()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid technician data");
        } else {
            final Technician technician =
                    technicianService.patch(id, patchTechnicianDto.email(), patchTechnicianDto.name(), patchTechnicianDto.surname(), patchTechnicianDto.phoneNumber());
            return ResponseEntity.status(HttpStatus.NO_CONTENT)
                    .body(technicianMapper.toDto(technician));
        }
    }
}
