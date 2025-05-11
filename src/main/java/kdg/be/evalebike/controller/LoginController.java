package kdg.be.evalebike.controller;

import kdg.be.evalebike.domain.Admin;
import kdg.be.evalebike.service.AdminService;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.servlet.ModelAndView;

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
    public ModelAndView registerTechnician() {
        ModelAndView mav = new ModelAndView("technician/register-technician");
        List<Admin> adminList = adminService.findAllAdmins();
        mav.addObject("adminList", adminList);
        return mav;
    }

    @GetMapping("/admin-register")
    public String registerAdminPage() {
        return "admin/add-admin";
    }
}
