package kdg.be.evalebike.webapi;

import jakarta.validation.Valid;
import kdg.be.evalebike.domain.CustomerTechnician;
import kdg.be.evalebike.security.CustomUserDetails;
import kdg.be.evalebike.service.CustomerTechnicianService;
import kdg.be.evalebike.webapi.dto.customertech.CustomerTechnicianAddedDTO;
import kdg.be.evalebike.webapi.dto.customertech.CustomerTechnicianDTO;
import kdg.be.evalebike.webapi.dto.customertech.CustomerTechnicianMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("api/customer-technicians")
@Slf4j
public class CustomerTechnicianApiController {

    private final CustomerTechnicianMapper customerTechnicianMapper;
    private final CustomerTechnicianService customerTechnicianService;


    public CustomerTechnicianApiController(CustomerTechnicianMapper customerTechnicianMapper, CustomerTechnicianService customerTechnicianService) {
        this.customerTechnicianMapper = customerTechnicianMapper;
        this.customerTechnicianService = customerTechnicianService;
    }

    @PostMapping
    public ResponseEntity<CustomerTechnicianDTO> addCustomer(@Valid @RequestBody CustomerTechnicianAddedDTO dto, @AuthenticationPrincipal CustomUserDetails userDetails) {
        log.info("Adding link between customer and technician {}", dto);
        CustomerTechnician link = customerTechnicianService.save(dto.customerId(),userDetails.getId());
        return ResponseEntity.status(HttpStatus.CREATED).body(customerTechnicianMapper.toDto(link));
    }
}
