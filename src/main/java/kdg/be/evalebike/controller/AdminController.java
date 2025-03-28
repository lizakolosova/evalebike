package kdg.be.evalebike.controller;

import kdg.be.evalebike.domain.Admin;
import kdg.be.evalebike.domain.Customer;
import kdg.be.evalebike.service.AdminService;
import kdg.be.evalebike.service.CustomerService;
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

    public AdminController(AdminService adminService, CustomerService customerService) {
        this.adminService = adminService;
        this.customerService = customerService;
    }

    @GetMapping()
    public String getAdmins(Model model) {
        List<Admin> admins = adminService.findAllAdmins();
        List<Customer> customers = customerService.getAllCustomers();
        model.addAttribute("admins", admins);
        model.addAttribute("customers", customers);
        return "admin/admin-list";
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

    //As an administrator, I want to be able to go to the user page and search a user using filters so that I can easily find any user, no matter if they are a technician or a customer.
    @GetMapping("/filter")
    public String adminSearch(@RequestParam(required = false) Integer id,
                              @RequestParam(required = false) String name,
                              @RequestParam(required = false) String surname,
                              @RequestParam(required = false) String email,
                              @RequestParam(required = false) Integer technicianId,
                              Model model) {
        List<Customer> filteredCustomers = customerService.filterCustomers(id, name, surname, email, technicianId);
        model.addAttribute("customers", filteredCustomers);
        return "admin/admin-search";
    }
}