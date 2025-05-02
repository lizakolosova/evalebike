package kdg.be.evalebike.webapi;

import jakarta.validation.Valid;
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
            @PathVariable Long userId,
            @RequestParam String token,
            @RequestBody @Valid PasswordDTO request) {

        userService.setInitialPassword(userId, token, request.newPassword());
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/current/password")
    public ResponseEntity<Void> changePassword(
            @AuthenticationPrincipal CustomUserDetails currentUser,
            @RequestBody @Valid ChangePasswordDTO request) {
        userService.changePassword(currentUser.getUser(), request.oldPassword(), request.newPassword());
        return ResponseEntity.noContent().build();
    }
}
