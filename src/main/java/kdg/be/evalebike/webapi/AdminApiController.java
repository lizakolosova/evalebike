package kdg.be.evalebike.webapi;


import jakarta.validation.Valid;
import kdg.be.evalebike.domain.Customer;
import kdg.be.evalebike.domain.Technician;
import kdg.be.evalebike.webapi.dto.customer.CustomerAddedDTO;
import kdg.be.evalebike.webapi.dto.customer.CustomerMapper;
import kdg.be.evalebike.webapi.dto.customer.CustomerResponseDTO;
import kdg.be.evalebike.webapi.dto.technician.TechnicianAddedDTO;
import kdg.be.evalebike.webapi.dto.technician.TechnicianMapper;
import kdg.be.evalebike.webapi.dto.technician.TechnicianResponseDTO;
import kdg.be.evalebike.service.AdminService;
import kdg.be.evalebike.service.CustomerService;
import kdg.be.evalebike.service.TechnicianService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admins")
@PreAuthorize("hasRole('ADMIN')")
public class AdminApiController {
    private final AdminService adminService;
    private final CustomerService customerService;
    private final CustomerMapper customerMapper;
    private final TechnicianService technicianService;
    private final TechnicianMapper technicianMapper;

    private static final Logger logger = LoggerFactory.getLogger(AdminApiController.class);

    public AdminApiController(AdminService adminService, CustomerService customerService, CustomerMapper customerMapper, TechnicianService technicianService, TechnicianMapper technicianMapper) {
        this.adminService = adminService;
        this.customerService = customerService;
        this.customerMapper = customerMapper;
        this.technicianService = technicianService;
        this.technicianMapper = technicianMapper;
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCustomer(@PathVariable("id") final int customerId) {
        logger.info("Deleting customer with id {}", customerId);
        customerService.remove(customerId);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("")
    public ResponseEntity<CustomerResponseDTO> addCustomer(@Valid @RequestBody CustomerAddedDTO customerDTO) {
        logger.info("Adding customer {}", customerDTO);

        Customer customer = customerMapper.toEntity(customerDTO);
        Customer savedCustomer = customerService.save(customer);
        CustomerResponseDTO responseDTO = customerMapper.toDto(savedCustomer);

        return ResponseEntity.status(HttpStatus.CREATED).body(responseDTO);
    }

    @PostMapping()
    public ResponseEntity<TechnicianResponseDTO> addTechnician(@Valid @RequestBody TechnicianAddedDTO technicianDTO) {
        Technician technician = technicianMapper.toEntity(technicianDTO); // Convert DTO to Entity
        Technician savedTechnician = technicianService.addTechnician(technician); // Save Technician
        TechnicianResponseDTO responseDTO = technicianMapper.toDto(savedTechnician); // Convert Entity to Response DTO
        return ResponseEntity.status(HttpStatus.CREATED).body(responseDTO);
    }

}
