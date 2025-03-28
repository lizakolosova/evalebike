package kdg.be.evalebike.controller;

import kdg.be.evalebike.domain.Admin;
import kdg.be.evalebike.domain.Customer;
import kdg.be.evalebike.domain.Technician;
import kdg.be.evalebike.service.AdminService;
import kdg.be.evalebike.service.CustomerService;
import kdg.be.evalebike.service.TechnicianService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.security.Principal;
import java.util.List;

@Controller
@RequestMapping("/admins")
public class AdminController {

    private final AdminService adminService;
    private final CustomerService customerService;
    private final TechnicianService technicianService;

    public AdminController(AdminService adminService, CustomerService customerService, TechnicianService technicianService) {
        this.adminService = adminService;
        this.customerService = customerService;
        this.technicianService = technicianService;
    }

    @GetMapping()
    public String getAdmins(Model model) {
        List<Admin> admins = adminService.findAllAdmins();
        List<Customer> customers = customerService.getAllCustomers();
        List<Technician> technicians = technicianService.getAllTechnicians();
        model.addAttribute("admins", admins);
        model.addAttribute("customers", customers);
        model.addAttribute("technicians", technicians);
        return "users-list";
    }
    @GetMapping("/add-admin")
    public String addAdminPage() {
        return "admin/add-admin";
    }

    @GetMapping("/add-location")
    public String showAddLocationForm(Model model, Principal principal) {
        Admin admin = adminService.find(principal.getName());
        model.addAttribute("adminId", admin.getId());
        return "/admin/add-location";
    }

}