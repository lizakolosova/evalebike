package kdg.be.evalebike.controller;

import kdg.be.evalebike.domain.Admin;
import kdg.be.evalebike.service.AdminService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;

@Controller
public class LoginController {

    private final AdminService adminService;

    public LoginController(AdminService adminService) {
        this.adminService = adminService;
    }
    @GetMapping("/login")
    public String showLoginForm() {
        return "login";
    }

    @GetMapping("technician-register")
    public String registerTechnician(Model model) {
        List<Admin> adminList = adminService.findAllAdmins();
        model.addAttribute("adminList", adminList);
        return "technician/register-technician";
    }
    @GetMapping("/customer-register")
    public String showRegisterPage() {
        return "register-customer";
    }

    @GetMapping("/admin-register")
    public String registerAdminPage() {
        return "admin/add-admin";
    }
}
