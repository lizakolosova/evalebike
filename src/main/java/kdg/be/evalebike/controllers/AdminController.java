package kdg.be.evalebike.controllers;

import kdg.be.evalebike.domain.Admin;
import kdg.be.evalebike.service.AdminServiceInt;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@Controller
public class AdminController {

    private static final Logger logger = LoggerFactory.getLogger(AdminController.class);

    private final AdminServiceInt adminService;

    public AdminController(AdminServiceInt adminService) {
        this.adminService = adminService;
    }

    @GetMapping("/admins")
    public String getAdmins(Model model) {
        List<Admin> admins = adminService.findAllAdmins();
        model.addAttribute("admins", admins);
        return "admin-list";
    }

    @GetMapping("/register")
    public String showRegistrationForm(Model model) {
        model.addAttribute("admin", new Admin());
        return "register";
    }

    @PostMapping("/register")
    public String registerAdmin(@RequestParam("username") String username,
                                @RequestParam("surname") String surname,
                                @RequestParam("password") String pass,
                                @RequestParam("phone") String phone) {

        adminService.addAdmin(username, surname, pass, phone);
        return "redirect:/admins";
    }

    @GetMapping("/login")
    public String showLoginForm() {
        return "login";
    }

    @PostMapping("/login")
    public String login(@RequestParam("username") String username,
                        @RequestParam("password") String password,
                        Model model) {

        boolean isAuthd = adminService.authenticate(username, password);

        if (isAuthd) {
            return "redirect:/admins";
        } else {
            model.addAttribute("error", "Invalid username or password");
            return "login";
        }
    }

    @GetMapping("/delete")
    public String deleteAdmin(@RequestParam("id") Long id) {
        adminService.removeAdmin(id);
        logger.info("Admin deleted with ID: {}", id);
        return "redirect:/admins";
    }
}
