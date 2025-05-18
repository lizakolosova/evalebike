package kdg.be.evalebike.controller;

import kdg.be.evalebike.service.UserAccountService;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.ModelAndView;

import java.util.Optional;

@Controller
@RequestMapping("/users")
public class UserController {

    private final UserAccountService userAccountService;

    public UserController(UserAccountService userAccountService) {
        this.userAccountService = userAccountService;
    }

    @GetMapping("/set-password")
    public ModelAndView showSetPasswordPage(
            @RequestParam String token,
            @RequestParam Integer userId) {
        Optional<String> error = userAccountService.validatePasswordSetupToken(token, userId);
        if (error.isPresent()) {
            ModelAndView modelAndView = new ModelAndView( "user/password-error");
            modelAndView.addObject("error", error.get());
            return modelAndView;
        }
        ModelAndView modelAndView = new ModelAndView( "user/password-set-form");
        modelAndView.addObject("token", token);
        modelAndView.addObject("userId", userId);
        return modelAndView;
    }
}
