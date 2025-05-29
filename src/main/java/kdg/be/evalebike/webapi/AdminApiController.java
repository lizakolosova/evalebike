package kdg.be.evalebike.webapi;


import jakarta.validation.Valid;
import kdg.be.evalebike.domain.*;
import kdg.be.evalebike.exception.NotFoundException;
import kdg.be.evalebike.security.CustomUserDetails;
import kdg.be.evalebike.service.CustomerService;
import kdg.be.evalebike.service.LocationService;
import kdg.be.evalebike.webapi.dto.admin.AddAdminDTO;
import kdg.be.evalebike.webapi.dto.admin.AdminDTO;
import kdg.be.evalebike.webapi.dto.admin.AdminMapper;
import kdg.be.evalebike.service.AdminService;
import kdg.be.evalebike.webapi.dto.admin.AdminPatchDTO;
import kdg.be.evalebike.webapi.dto.customer.CustomerFilterDTO;
import kdg.be.evalebike.webapi.dto.customer.CustomerMapper;
import kdg.be.evalebike.webapi.dto.location.AddLocationDTO;
import kdg.be.evalebike.webapi.dto.location.LocationDTO;
import kdg.be.evalebike.webapi.dto.location.LocationMapper;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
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
    private final LocationService locationService;
    private final LocationMapper locationMapper;

    public AdminApiController(AdminService adminService, AdminMapper adminMapper, CustomerService customerService, CustomerMapper customerMapper, LocationService locationService, LocationMapper locationMapper) {
        this.adminService = adminService;
        this.adminMapper = adminMapper;
        this.customerService = customerService;
        this.customerMapper = customerMapper;
        this.locationService = locationService;
        this.locationMapper = locationMapper;
    }

    @PostMapping()
    public ResponseEntity<AdminDTO> add(@RequestBody @Valid final AddAdminDTO addAdminDto,
                                        @AuthenticationPrincipal final CustomUserDetails customUserDetails) {
        UserStatus status = getUserStatus(customUserDetails);

        Admin admin = adminService.add(
                addAdminDto.name(),
                addAdminDto.surname(),
                addAdminDto.email(),
                addAdminDto.phoneNumber(),
                addAdminDto.password(),
                status
        );

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(adminMapper.toAdminDto(admin));
    }

    private static UserStatus getUserStatus(CustomUserDetails customUserDetails) {
        Object currentUser = customUserDetails.getUser();
        UserStatus status;

        if (currentUser instanceof SuperAdmin) {
            status = UserStatus.APPROVED;
        } else if (currentUser instanceof Admin) {
            status = UserStatus.PENDING;
        } else {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Unauthorized user type");
        }
        return status;
    } //I think I can move it to user service

    @PostMapping("/{id}/locations")
    public ResponseEntity<LocationDTO> add(@RequestBody @Valid final AddLocationDTO addLocationDto, @PathVariable final int id, BindingResult bindingResult) {
        if (bindingResult.hasErrors()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid location data");
        }
        final Location location = locationService.add(addLocationDto.shopName(), addLocationDto.address(), addLocationDto.zipcode(), addLocationDto.city(), id);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(locationMapper.toLocationDTO(location));

    }

    @PostMapping("/filter")
    public ResponseEntity<List<CustomerFilterDTO>> filter(@RequestParam(required = false) Integer id,
                                                          @RequestParam(required = false) String name,
                                                          @RequestParam(required = false) String surname,
                                                          @RequestParam(required = false) String email,
                                                          @RequestParam(required = false) Integer technicianId) {

        technicianId = technicianId != null ? technicianId : 0;

        List<Customer> customers = customerService.filterCustomers(id,name, surname, email, technicianId);

        List<CustomerFilterDTO> responseDTOs = customers.stream()
                .map(customerMapper::toFilterDTO)
                .collect(Collectors.toList());

        return ResponseEntity.ok(responseDTOs);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> remove(
            @PathVariable("id") final Integer id) {
        try {
            adminService.remove(id);
            return ResponseEntity.noContent().build();
        } catch (NotFoundException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @PatchMapping("/{id}")
    public ResponseEntity<Void> patchAdmin(
            @PathVariable("id") final Integer id,
            @RequestBody @Valid final AdminPatchDTO patchAdminDto) {

        try {
            adminService.patch(
                    id,
                    patchAdminDto.email(),
                    patchAdminDto.name(),
                    patchAdminDto.surname(),
                    patchAdminDto.phoneNumber()
            );
            return ResponseEntity.noContent().build();
        } catch (NotFoundException e) {
            return ResponseEntity.notFound().build();
        }
    }

}
