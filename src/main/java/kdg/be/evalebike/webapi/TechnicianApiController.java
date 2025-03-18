package kdg.be.evalebike.webapi;


import jakarta.validation.Valid;
import kdg.be.evalebike.domain.Technician;
import kdg.be.evalebike.service.TechnicianService;
import kdg.be.evalebike.webapi.dto.technician.TechnicianAddedDTO;
import kdg.be.evalebike.webapi.dto.technician.TechnicianMapper;
import kdg.be.evalebike.webapi.dto.technician.TechnicianResponseDTO;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/technician")
public class TechnicianApiController {
    private final TechnicianService technicianService;
    private final TechnicianMapper technicianMapper;

    public TechnicianApiController(TechnicianService technicianService, TechnicianMapper technicianMapper) {
        this.technicianService = technicianService;
        this.technicianMapper = technicianMapper;
    }


    @PostMapping()
    public ResponseEntity<TechnicianResponseDTO> technicianSignUp(@Valid @RequestBody TechnicianAddedDTO technicianDTO) {
        Technician technician = technicianMapper.toEntity(technicianDTO); // Convert DTO to Entity
        Technician savedTechnician = technicianService.addTechnician(technician); // Save Technician
        TechnicianResponseDTO responseDTO = technicianMapper.toDto(savedTechnician); // Convert Entity to Response DTO
        return ResponseEntity.status(HttpStatus.CREATED).body(responseDTO);
    }

//    // We need to change the mapping here
//    @GetMapping("/testpage")
//    public ResponseEntity<?> getTestData() {
//        List<Customer> customers = customerService.getAllCustomers();
//
//        if (customers.isEmpty()) {
//            return ResponseEntity.badRequest().body("No customers have bee nfoudn");
//        }
//
//        Customer customer = customers.getLast();
//        Bike latestBike = customer.getBikes().getFirst();
//
//        return ResponseEntity.ok(new CustomerBikeDTO(
//                customer.getName(),
//                customer.getSurname(),
//                customer.getEmail(),
//                customer.getPhoneNumber(),
//                customer.getPassword(),
//                latestBike.getBrand(),
//                latestBike.getMotorType(),
//                latestBike.getDescription()
//        ));
//    }
}
