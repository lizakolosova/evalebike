package kdg.be.evalebike.webapi;


import jakarta.validation.Valid;
import kdg.be.evalebike.domain.Customer;
import kdg.be.evalebike.dto.CustomerAddedDTO;
import kdg.be.evalebike.dto.CustomerMapper;
import kdg.be.evalebike.dto.CustomerResponseDTO;
import kdg.be.evalebike.service.AdminService;
import kdg.be.evalebike.service.CustomerService;
import kdg.be.evalebike.service.TechnicianService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admins")
public class AdminApiController {
    private final AdminService adminService;
    private final CustomerService customerService;
    private final CustomerMapper customerMapper;

    private static final Logger logger = LoggerFactory.getLogger(AdminApiController.class);

    public AdminApiController(AdminService adminService, CustomerService customerService, CustomerMapper customerMapper) {
        this.adminService = adminService;
        this.customerService = customerService;
        this.customerMapper = customerMapper;
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCustomer(@PathVariable("id") final int customerId) {
        logger.info("Deleting customer with id {}", customerId);
        customerService.remove(customerId);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/add-customers")
    public ResponseEntity<CustomerResponseDTO> addCustomer(@Valid @RequestBody CustomerAddedDTO customerDTO) {
        logger.info("Adding customer {}", customerDTO);

        Customer customer = customerMapper.toEntity(customerDTO);
        Customer savedCustomer = customerService.save(customer);
        CustomerResponseDTO responseDTO = customerMapper.toDto(savedCustomer);

        return ResponseEntity.status(HttpStatus.CREATED).body(responseDTO);
    }
}
