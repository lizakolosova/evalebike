package kdg.be.evalebike.webapi;


import kdg.be.evalebike.service.UserAccountService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/superadmins")
public class SuperAdminApiController {

    final private UserAccountService userAccountService;

    public SuperAdminApiController(UserAccountService userAccountService) {
        this.userAccountService = userAccountService;
    }

    @PostMapping("/approve/{id}")
    public ResponseEntity<String> approveUserAccount(@PathVariable Integer id) {
        boolean result = userAccountService.approveUser(id);

        if (result) {
            return ResponseEntity.ok("User approved successfully.");
        } else {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("User could not be approved.");
        }
    }

    @PostMapping("/reject/{id}")
    public ResponseEntity<String> rejectUserAccount(@PathVariable Integer id) {
        boolean result = userAccountService.rejectUser(id);
        if (result) {
            return ResponseEntity.ok("User rejected successfully.");
        } else {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("User could not be rejected.");
        }
    }
}
