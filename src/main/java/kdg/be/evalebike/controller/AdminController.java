package kdg.be.evalebike.controller;

import kdg.be.evalebike.domain.Admin;
import kdg.be.evalebike.domain.Customer;
import kdg.be.evalebike.domain.Technician;
import kdg.be.evalebike.security.CustomUserDetails;
import kdg.be.evalebike.service.AdminService;
import kdg.be.evalebike.service.BenchService;
import kdg.be.evalebike.service.CustomerService;
import kdg.be.evalebike.service.TechnicianService;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.ModelAndView;

import java.util.List;

@Controller
@RequestMapping("/admins")
public class AdminController {

    private final AdminService adminService;
    private final CustomerService customerService;
    private final TechnicianService technicianService;
    private final BenchService benchService;

    public AdminController(AdminService adminService, CustomerService customerService, TechnicianService technicianService, BenchService benchService) {
        this.adminService = adminService;
        this.customerService = customerService;
        this.technicianService = technicianService;
        this.benchService = benchService;
    }

    @GetMapping("/user-list")
    public ModelAndView getAdmins() {
        ModelAndView mav = new ModelAndView("superadmin/users-list");
        List<Admin> admins = adminService.findAllAdmins();
        List<Customer> customers = customerService.getAllCustomers();
        List<Technician> technicians = technicianService.getAllTechnicians();
        mav.addObject("admins", admins);
        mav.addObject("customers", customers);
        mav.addObject("technicians", technicians); //add ViewModel
        return mav;
    }

    @GetMapping("/account")
    @Transactional
    public ModelAndView getAccount(@AuthenticationPrincipal CustomUserDetails customUserDetails) {
        var mav = new ModelAndView("admin/admin-overview");
        Admin admin = adminService.getAdmin(customUserDetails.getId());
        mav.addObject("admin", admin);
        return mav;
    }

    @GetMapping("/add-location")
    public ModelAndView showAddLocationForm(@AuthenticationPrincipal CustomUserDetails userDetails) {
        ModelAndView mav = new ModelAndView("admin/add-location");
        mav.addObject("adminId", userDetails.getId());
        return mav;
    }


}