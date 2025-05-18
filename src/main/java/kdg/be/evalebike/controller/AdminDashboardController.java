package kdg.be.evalebike.controller;

import kdg.be.evalebike.domain.Bench;
import kdg.be.evalebike.domain.ErrorLog;
import kdg.be.evalebike.service.implementation.AdminDashboardServiceImpl;
import kdg.be.evalebike.service.implementation.ErrorLogServiceImpl;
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
public class AdminDashboardController {

    private final AdminDashboardServiceImpl adminDashboardServiceImpl;
    private final ErrorLogServiceImpl errorLogServiceImpl;

    public AdminDashboardController(AdminDashboardServiceImpl adminDashboardServiceImpl, ErrorLogServiceImpl errorLogServiceImpl) {
        this.adminDashboardServiceImpl = adminDashboardServiceImpl;
        this.errorLogServiceImpl = errorLogServiceImpl;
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

    @GetMapping("/searchBench")
    public ModelAndView searchBench(@RequestParam(value = "status", required = false) Boolean status) {
        ModelAndView modelAndView = new ModelAndView("admin/benches");
        int activeBenchesCount = adminDashboardServiceImpl.getActiveBenches();
        int totalBenchesCount = adminDashboardServiceImpl.getTotalBenches();

        List<Bench> benches = adminDashboardServiceImpl.searchBenches(status);

        modelAndView.addObject("activeBenches", activeBenchesCount);
        modelAndView.addObject("totalBenches", totalBenchesCount);
        modelAndView.addObject("benches", benches);
        modelAndView.addObject("status", status); //add ViewModel
        return modelAndView;
    }

    @GetMapping("/errors")
    public ModelAndView viewAllErrors() {
        ModelAndView modelAndView = new ModelAndView("admin/error-list");
        List<ErrorLog> errors = errorLogServiceImpl.getAllErrors();
        modelAndView.addObject("errors", errors);


        // Add this solution map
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
