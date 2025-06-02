package kdg.be.evalebike.webapi;

import kdg.be.evalebike.domain.UserAccount;
import kdg.be.evalebike.security.CustomUserDetails;
import kdg.be.evalebike.service.UserAccountService;
import kdg.be.evalebike.webapi.dto.password.ChangePasswordDTO;
import kdg.be.evalebike.webapi.dto.password.PasswordDTO;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;


@RestController
@RequestMapping("/api/users")
public class UserApiController {

    private final UserAccountService userService;

    public UserApiController(UserAccountService userService) {
        this.userService = userService;
    }

    @PatchMapping("/{userId}/password")
    public ResponseEntity<Void> setInitialPassword(
            @PathVariable int userId,
            @RequestParam String token,
            @RequestBody PasswordDTO request) {

        userService.setInitialPassword(userId, token, request.newPassword());
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{userId}/new-password")
    public ResponseEntity<Void> changePassword(
            @PathVariable int userId,
            @RequestParam String token,
            @RequestBody ChangePasswordDTO request) {

        userService.changePassword(userId, request.oldPassword(), request.newPassword(), token);
        return ResponseEntity.noContent().build();
    }
    @PostMapping("/{id}/send-email")
    public ResponseEntity<Void> sendPasswordEmail(@PathVariable int id) {
        UserAccount user = userService.findById(id);
        userService.sendPasswordEmail(user);
        return ResponseEntity.ok().build();
    }
}
