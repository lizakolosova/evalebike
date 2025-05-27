package kdg.be.evalebike.webapi;


import jakarta.validation.Valid;
import kdg.be.evalebike.domain.Customer;
import kdg.be.evalebike.security.CustomUserDetails;
import kdg.be.evalebike.service.CustomerService;
import kdg.be.evalebike.service.UserAccountService;
import kdg.be.evalebike.webapi.dto.customer.CustomerAddedDTO;
import kdg.be.evalebike.webapi.dto.customer.CustomerMapper;
import kdg.be.evalebike.webapi.dto.customer.CustomerPatchDTO;
import kdg.be.evalebike.webapi.dto.customer.CustomerResponseDTO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;


@RestController
@RequestMapping("/api/customers")
public class CustomerApiController {

    private final CustomerService customerService;
    private final CustomerMapper customerMapper;
    private final UserAccountService userAccountService;

    private static final Logger logger = LoggerFactory.getLogger(CustomerApiController.class);

    public CustomerApiController(CustomerService customerService, CustomerMapper customerMapper, UserAccountService userAccountService) {
        this.customerService = customerService;
        this.customerMapper = customerMapper;
        this.userAccountService = userAccountService;
    }

    @PostMapping
    public ResponseEntity<CustomerResponseDTO> addCustomer(@Valid @RequestBody CustomerAddedDTO customerDTO, @AuthenticationPrincipal CustomUserDetails userDetails) {
        logger.info("Adding customer {}", customerDTO);
        Customer customer = customerMapper.toEntity(customerDTO);
        Customer savedCustomer = customerService.save(customer, userDetails);
        CustomerResponseDTO responseDTO = customerMapper.toDto(savedCustomer);
        userAccountService.sendPasswordSetupEmail(savedCustomer);
        logger.info("Customer added with id {}", savedCustomer.getId());
        return ResponseEntity.status(HttpStatus.CREATED).body(responseDTO);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCustomer(@PathVariable("id") final int customerId) {
        logger.info("Deleting customer with id {}", customerId);
        customerService.remove(customerId);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}")
    public ResponseEntity<CustomerResponseDTO> patch(@PathVariable("id") final Integer id,
                                                     @RequestBody @Valid final CustomerPatchDTO patchCustomerDto, BindingResult bindingResult) {
        if (bindingResult.hasErrors()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid customer data");
        }
        try {
            final Customer customer = customerService.patch(id, patchCustomerDto.email(),
                    patchCustomerDto.name(), patchCustomerDto.surname(), patchCustomerDto.phoneNumber());
            CustomerResponseDTO responseDTO = customerMapper.toDto(customer);
            return ResponseEntity.ok(responseDTO); // Return 200 OK with updated data
        } catch (Exception e) {
            logger.error("Error updating customer with id {}: {}", id, e.getMessage());
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Failed to update customer");
        }
    }
}
