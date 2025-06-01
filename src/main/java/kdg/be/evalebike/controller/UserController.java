package kdg.be.evalebike.controller;

import kdg.be.evalebike.exception.InvalidTokenException;
import kdg.be.evalebike.service.UserAccountService;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.ModelAndView;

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
        try {
            userAccountService.validatePasswordSetupToken(token, userId);
            ModelAndView modelAndView = new ModelAndView("user/password-set-form");
            modelAndView.addObject("token", token);
            modelAndView.addObject("userId", userId);
            return modelAndView;
        } catch (InvalidTokenException ex) {
            ModelAndView modelAndView = new ModelAndView("user/password-error");
            modelAndView.addObject("error", ex.getMessage());
            return modelAndView;
        }
    }

    @GetMapping("/reset-password")
    public ModelAndView showUpdatePasswordPage(
            @RequestParam String token,
            @RequestParam Integer userId) {
        try {
            userAccountService.validatePasswordSetupToken(token, userId);
            ModelAndView modelAndView = new ModelAndView("user/password-update-form");
            modelAndView.addObject("token", token);
            modelAndView.addObject("userId", userId);
            return modelAndView;
        } catch (InvalidTokenException ex) {
            ModelAndView modelAndView = new ModelAndView("user/password-error");
            modelAndView.addObject("error", ex.getMessage());
            return modelAndView;
        }
    }
}
