package kdg.be.evalebike.controller;

import kdg.be.evalebike.service.UserAccountService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.Optional;

@Controller
@RequestMapping("/users")
public class UserController {

    private final UserAccountService userAccountService;

    public UserController(UserAccountService userAccountService) {
        this.userAccountService = userAccountService;
    }

    @GetMapping("/set-password")
    public String showSetPasswordPage(
            @RequestParam String token,
            @RequestParam Integer userId,
            Model model) {

        Optional<String> error = userAccountService.validatePasswordSetupToken(token, userId);
        if (error.isPresent()) {
            model.addAttribute("error", error.get());
            return "password/password-error";
        }

        model.addAttribute("token", token);
        model.addAttribute("userId", userId);
        return "password/password-set-form";
    }

}
