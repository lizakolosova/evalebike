package kdg.be.evalebike.webapi;

import jakarta.validation.Valid;
import kdg.be.evalebike.domain.Admin;
import kdg.be.evalebike.service.AdminService;
import kdg.be.evalebike.webapi.dto.admin.AddAdminDto;
import kdg.be.evalebike.webapi.dto.admin.AdminDto;
import kdg.be.evalebike.webapi.dto.admin.AdminMapper;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/superadmins")
public class SuperAdminApiController {

    private final AdminService adminService;
    private final AdminMapper adminMapper;

    public SuperAdminApiController(AdminService adminService, AdminMapper adminMapper) {
        this.adminService = adminService;
        this.adminMapper = adminMapper;
    }


    @PostMapping("/{id}/admins")
    public ResponseEntity<AdminDto> add(@PathVariable int id, @RequestBody @Valid final AddAdminDto addAdminDto, BindingResult bindingResult) {
        if (bindingResult.hasErrors()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid admin data");
        }
        final Admin admin = adminService.add(addAdminDto.name(), addAdminDto.surname(), addAdminDto.email(), addAdminDto.phoneNumber(), addAdminDto.password(), id);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(adminMapper.toAdminDto(admin));
    }
}
