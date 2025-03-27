package kdg.be.evalebike.webapi;


import jakarta.validation.Valid;
import kdg.be.evalebike.domain.Admin;
import kdg.be.evalebike.domain.Location;
import kdg.be.evalebike.service.LocationService;
import kdg.be.evalebike.webapi.dto.admin.AddAdminDTO;
import kdg.be.evalebike.webapi.dto.admin.AdminDTO;
import kdg.be.evalebike.webapi.dto.admin.AdminMapper;
import kdg.be.evalebike.service.AdminService;
import kdg.be.evalebike.webapi.dto.location.AddLocationDTO;
import kdg.be.evalebike.webapi.dto.location.LocationDTO;
import kdg.be.evalebike.webapi.dto.location.LocationMapper;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/admins")
public class AdminApiController {
    private final AdminService adminService;
    private final AdminMapper adminMapper;
    private final LocationService locationService;
    private final LocationMapper locationMapper;

    public AdminApiController(AdminService adminService, AdminMapper adminMapper, LocationService locationService, LocationMapper locationMapper) {
        this.adminService = adminService;
        this.adminMapper = adminMapper;
        this.locationService = locationService;
        this.locationMapper = locationMapper;
    }

    @PostMapping()
    public ResponseEntity<AdminDTO> add(@RequestBody @Valid final AddAdminDTO addAdminDto, BindingResult bindingResult) {
        if (bindingResult.hasErrors()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid admin data");
        }
        final Admin admin = adminService.add(addAdminDto.name(), addAdminDto.surname(), addAdminDto.email(), addAdminDto.phoneNumber(), addAdminDto.password());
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
}
