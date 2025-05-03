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
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.security.core.Authentication;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/admins")
@AllArgsConstructor
public class AdminApiController {
    private final AdminService adminService;
    private final AdminMapper adminMapper;
    private final CustomerService customerService;
    private final CustomerMapper customerMapper;
    private final LocationService locationService;
    private final LocationMapper locationMapper;

    @PostMapping()
    public ResponseEntity<AdminDTO> add(@RequestBody @Valid final AddAdminDTO addAdminDto,
                                        BindingResult bindingResult,
                                        Authentication authentication) {
        if (bindingResult.hasErrors()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid admin data");
        }

        // Get current user details from the authentication object
        CustomUserDetails customUserDetails = (CustomUserDetails) authentication.getPrincipal();
        // Retrieve the actual User object (Admin, SuperAdmin, etc.)
        Object currentUser = customUserDetails.getUser();

        UserStatus status;

        // Check if the current user is a SuperAdmin
        if (currentUser instanceof SuperAdmin) {
            status = UserStatus.APPROVED; // SuperAdmin adds Admin -> APPROVED
        } else if (currentUser instanceof Admin currentAdmin) {
            // Determine if the admin is adding themselves or another admin
            status = UserStatus.PENDING;
        } else {
            // Unauthorized user type
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Unauthorized user type");
        }

        // Now create the new admin with the determined status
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

    @PostMapping("/{id}/locations")
    public ResponseEntity<LocationDTO> add(@RequestBody @Valid final AddLocationDTO addLocationDto, @PathVariable final int id, BindingResult bindingResult) {
        if (bindingResult.hasErrors()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid location data");
        }
        final Location location = locationService.add(addLocationDto.shopName(), addLocationDto.address(), addLocationDto.zipcode(), addLocationDto.city(), id);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(locationMapper.toLocationDTO(location));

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
    public ResponseEntity<AdminPatchDTO> patchAdmin(
            @PathVariable("id") final Integer id,
            @RequestBody @Valid final AdminPatchDTO patchAdminDto,
            BindingResult bindingResult) {

        if (bindingResult.hasErrors()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid admin data");
        } else {
            final Admin admin = adminService.patch(
                    id,
                    patchAdminDto.email(),
                    patchAdminDto.name(),
                    patchAdminDto.surname(),
                    patchAdminDto.phoneNumber()
            );
            return ResponseEntity.status(HttpStatus.NO_CONTENT)
                    .body(adminMapper.toDto(admin));
        }
    }
}
