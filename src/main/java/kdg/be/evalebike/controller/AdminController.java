package kdg.be.evalebike.controller;

import kdg.be.evalebike.domain.*;
import kdg.be.evalebike.security.CustomUserDetails;
import kdg.be.evalebike.service.*;
import kdg.be.evalebike.service.implementation.AdminDashboardServiceImpl;
import kdg.be.evalebike.service.implementation.ErrorLogServiceImpl;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.ModelAndView;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/admins")
public class AdminController {

    private final AdminService adminService;
    private final CustomerService customerService;
    private final TechnicianService technicianService;
    private final TestExecutionService testExecutionService;
    private final BikeService bikeService;
    private final AdminDashboardServiceImpl adminDashboardServiceImpl;
    private final ErrorLogServiceImpl errorLogServiceImpl;

    public AdminController(AdminService adminService, CustomerService customerService, TechnicianService technicianService, TestExecutionService testExecutionService, BikeService bikeService, AdminDashboardServiceImpl adminDashboardServiceImpl, ErrorLogServiceImpl errorLogServiceImpl) {
        this.adminService = adminService;
        this.customerService = customerService;
        this.technicianService = technicianService;
        this.testExecutionService = testExecutionService;
        this.bikeService = bikeService;
        this.adminDashboardServiceImpl = adminDashboardServiceImpl;
        this.errorLogServiceImpl = errorLogServiceImpl;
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
    @GetMapping("/dashboard")
    public ModelAndView adminDashboard() {
        ModelAndView modelAndView = new ModelAndView("admin/admin-dashboard");
        modelAndView.addObject("activeBenches", adminDashboardServiceImpl.getActiveBenches());
        modelAndView.addObject("totalBenches", adminDashboardServiceImpl.getTotalBenches());
        modelAndView.addObject("recentErrors", adminDashboardServiceImpl.getRecentErrors());
        long totalErrors = errorLogServiceImpl.getTotalErrorCount();
        modelAndView.addObject("errorCounts", totalErrors );
        modelAndView.addObject("recentErrorLogs", errorLogServiceImpl.getRecentErrors());
        modelAndView.addObject("recentActivities", adminDashboardServiceImpl.getRecentActivityLogs()); //add ViewModel
        return modelAndView;
    }

    @GetMapping("/benches")
    public ModelAndView showBenches(@AuthenticationPrincipal CustomUserDetails customUserDetails,
                                    @RequestParam(value = "status", required = false) Boolean status) {
        ModelAndView modelAndView = new ModelAndView("admin/benches");

        boolean isSuperAdmin = customUserDetails.getAuthorities().stream()
                .anyMatch(auth -> auth.getAuthority().equals("ROLE_SUPERADMIN"));

        List<Bench> benches;
        int activeBenches;
        int totalBenches;

        if (isSuperAdmin) {
            // Super admin sees all benches
            benches = adminDashboardServiceImpl.searchBenches(status);
            activeBenches = adminDashboardServiceImpl.getActiveBenches();
            totalBenches = adminDashboardServiceImpl.getTotalBenches();
        } else {
            // Regular admin sees only benches in their shop
            int adminId = customUserDetails.getId();
            benches = adminDashboardServiceImpl.searchBenchesByAdmin(adminId, status);
            activeBenches = Math.toIntExact(benches.stream().filter(Bench::isActive).count());
            totalBenches = benches.size();
        }

        modelAndView.addObject("benches", benches);
        modelAndView.addObject("activeBenches", activeBenches);
        modelAndView.addObject("totalBenches", totalBenches);
        modelAndView.addObject("status", status);
        modelAndView.addObject("isSuperAdmin", isSuperAdmin);

        return modelAndView;
    }

    @GetMapping("/searchBench")
    public ModelAndView searchBench(@RequestParam(value = "status", required = false) Boolean status) {
        // Redirect to the benches endpoint with the status filter
        return new ModelAndView("redirect:/admins/benches?status=" + (status != null ? status : ""));
    }

    @GetMapping("/errors")
    public ModelAndView viewAllErrors() {
        ModelAndView modelAndView = new ModelAndView("admin/error-list");
        List<ErrorLog> errors = errorLogServiceImpl.getAllErrors();
        modelAndView.addObject("errors", errors);

        Map<String, List<String>> solutionMap = new HashMap<>();
        solutionMap.put("Software crash", List.of(
                "Restart the software application",
                "Update to the latest software version",
                "Check system logs for specific error codes"
        ));
        solutionMap.put("Calibration needed", List.of(
                "Run automatic calibration routine",
                "Perform manual calibration"
        ));
        solutionMap.put("Power Supply issue", List.of(
                "Check power cables and connections",
                "Test with a different power supply"
        ));
        solutionMap.put("Communication error", List.of(
                "Check network connections",
                "Restart communication services"
        ));

        modelAndView.addObject("solutionMap", solutionMap);

        return modelAndView;
    }
}