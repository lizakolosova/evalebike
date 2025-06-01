package kdg.be.evalebike.controller;

import kdg.be.evalebike.domain.Admin;
import kdg.be.evalebike.domain.Location;
import kdg.be.evalebike.service.AdminService;
import kdg.be.evalebike.service.LocationService;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.servlet.ModelAndView;

import java.util.List;

@Controller
public class LoginController {

    private final LocationService locationService;

    public LoginController(LocationService locationService) {
        this.locationService = locationService;
    }
    @GetMapping("/login")
    public String showLoginForm() {
        return "login";
    }

    @GetMapping("technician-register")
    public ModelAndView registerTechnician() {
        ModelAndView mav = new ModelAndView("technician/register-technician");
        List<Location> locations = locationService.findAll();
        mav.addObject("locations", locations);
        return mav;
    }

    @GetMapping("/admin-register")
    public String registerAdminPage() {
        return "admin/add-admin";
    }
}
