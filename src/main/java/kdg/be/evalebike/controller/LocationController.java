package kdg.be.evalebike.controller;

import kdg.be.evalebike.domain.Admin;
import kdg.be.evalebike.service.AdminService;
import kdg.be.evalebike.service.LocationService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.security.Principal;

@Controller
@RequestMapping("/locations")
public class LocationController {

    private final AdminService adminService;

    public LocationController(AdminService adminService) {
        this.adminService = adminService;
    }

    @GetMapping("/add-location")
    public String showAddLocationForm(Model model, Principal principal) {
        Admin admin = adminService.find(principal.getName());
        model.addAttribute("adminId", admin.getId());
        return "/admin/add-location";
    }

}
