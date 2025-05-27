package kdg.be.evalebike.controller;

import kdg.be.evalebike.domain.Admin;
import kdg.be.evalebike.domain.BikeTestExecution;
import kdg.be.evalebike.domain.Customer;
import kdg.be.evalebike.domain.Technician;
import kdg.be.evalebike.security.CustomUserDetails;
import kdg.be.evalebike.service.*;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.ModelAndView;

import java.util.List;

@Controller
@RequestMapping("/admins")
public class AdminController {

    private final AdminService adminService;
    private final CustomerService customerService;
    private final TechnicianService technicianService;
    private final TestExecutionService testExecutionService;
    private final BikeService bikeService;

    public AdminController(AdminService adminService, CustomerService customerService, TechnicianService technicianService, TestExecutionService testExecutionService, BikeService bikeService) {
        this.adminService = adminService;
        this.customerService = customerService;
        this.technicianService = technicianService;
        this.testExecutionService = testExecutionService;
        this.bikeService = bikeService;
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

    @GetMapping("/history")
    public ModelAndView getTestHistoryPage(@AuthenticationPrincipal CustomUserDetails userDetails,
                                           @RequestParam(required = false) String brand,
                                           @RequestParam(required = false) String type) {
        ModelAndView modelAndView = new ModelAndView("test/test-history");
        List<BikeTestExecution> executions = testExecutionService.getAllExecutionsForAdmin(userDetails.getId(), brand, type);

        modelAndView.addObject("testExecutions", executions);

        modelAndView.addObject("brandOptions", bikeService.getBrandsForTechnician(userDetails.getId()));
        modelAndView.addObject("bikeOptions", bikeService.getMotorTypesByTechnicianId(userDetails.getId()));
        return modelAndView;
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