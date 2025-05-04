package kdg.be.evalebike.controller;

import kdg.be.evalebike.domain.Admin;
import kdg.be.evalebike.domain.Customer;
import kdg.be.evalebike.domain.Technician;
import kdg.be.evalebike.service.AdminService;
import kdg.be.evalebike.service.CustomerService;
import kdg.be.evalebike.service.TechnicianService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.ModelAndView;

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

    @GetMapping("/user-list")
    public String getAdmins(Model model) {
        List<Admin> admins = adminService.findAllAdmins();
        List<Customer> customers = customerService.getAllCustomers();
        List<Technician> technicians = technicianService.getAllTechnicians();
        model.addAttribute("admins", admins);
        model.addAttribute("customers", customers);
        model.addAttribute("technicians", technicians);
        return "superadmin/users-list";
    } //viewmodel

    @GetMapping("/add-location")
    public ModelAndView showAddLocationForm(Principal principal) {
        ModelAndView modelAndView = new ModelAndView("admin/add-location");
        Admin admin = adminService.find(principal.getName());
        modelAndView.addObject("adminId", admin.getId());
        return modelAndView;
    }
}