package kdg.be.evalebike.webapi;


import jakarta.validation.Valid;
import kdg.be.evalebike.domain.Admin;
import kdg.be.evalebike.domain.Customer;
import kdg.be.evalebike.service.CustomerService;
import kdg.be.evalebike.webapi.dto.admin.AddAdminDto;
import kdg.be.evalebike.webapi.dto.admin.AdminDto;
import kdg.be.evalebike.webapi.dto.admin.AdminMapper;
import kdg.be.evalebike.service.AdminService;
import kdg.be.evalebike.webapi.dto.customer.CustomerFilterDTO;
import kdg.be.evalebike.webapi.dto.customer.CustomerMapper;
import kdg.be.evalebike.webapi.dto.customer.CustomerResponseDTO;
import kdg.be.evalebike.webapi.dto.technician.TechnicianMapper;
import kdg.be.evalebike.webapi.dto.technician.TechnicianResponseDTO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/admins")
public class AdminApiController {
    private final AdminService adminService;
    private final AdminMapper adminMapper;
    private final CustomerService customerService;
    private final CustomerMapper customerMapper;
    private final TechnicianMapper technicianMapper;
    private Logger logger = LoggerFactory.getLogger(AdminApiController.class);


    public AdminApiController(AdminService adminService, AdminMapper adminMapper, CustomerService customerService, CustomerService customerService1, CustomerMapper customerMapper, TechnicianMapper technicianMapper) {
        this.adminService = adminService;
        this.adminMapper = adminMapper;
        this.customerService = customerService1;
        this.customerMapper = customerMapper;
        this.technicianMapper = technicianMapper;
    }

    @PostMapping()
    public ResponseEntity<AdminDto> add(@RequestBody @Valid final AddAdminDto addAdminDto, BindingResult bindingResult) {
        if (bindingResult.hasErrors()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid admin data");
        }
        final Admin admin = adminService.add(addAdminDto.name(), addAdminDto.surname(), addAdminDto.email(), addAdminDto.phoneNumber(), addAdminDto.password());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(adminMapper.toAdminDto(admin));
    }

    //As an administrator, I want to be able to go to the user page and search a user using filters so that I can easily find any user, no matter if they are a technician or a customer.
    @PostMapping("/filter")
    public ResponseEntity<List<CustomerFilterDTO>> filter(@RequestParam(required = false) Integer id,
                                                          @RequestParam(required = false) String name,
                                                          @RequestParam(required = false) String surname,
                                                          @RequestParam(required = false) String email,
                                                          @RequestParam(required = false) Integer technicianId) {

        // Set technicianId to 0 if not provided
        technicianId = technicianId != null ? technicianId : 0;

        // Call service to filter customers
        List<Customer> customers = customerService.filterCustomers(id,name, surname, email, technicianId);

        // Convert to CustomerFilterDTO
        List<CustomerFilterDTO> responseDTOs = customers.stream()
                .map(customerMapper::toFilterDTO) // Use the new mapping method
                .collect(Collectors.toList());

        return ResponseEntity.ok(responseDTOs);
    }



}
