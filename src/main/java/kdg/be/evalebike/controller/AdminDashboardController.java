package kdg.be.evalebike.controller;

import kdg.be.evalebike.domain.Bench;
import kdg.be.evalebike.service.implementation.AdminDashboardServiceImpl;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@Controller
@RequestMapping("/admins")
public class AdminDashboardController {

    private final AdminDashboardServiceImpl adminDashboardServiceImpl;

    public AdminDashboardController(AdminDashboardServiceImpl adminDashboardServiceImpl) {
        this.adminDashboardServiceImpl = adminDashboardServiceImpl;
    }

    @GetMapping("/dashboard")
    public String adminDashboard(Model model) {
        model.addAttribute("activeBenches", adminDashboardServiceImpl.getActiveBenches());
        model.addAttribute("totalBenches", adminDashboardServiceImpl.getTotalBenches());
        model.addAttribute("recentErrors", adminDashboardServiceImpl.getRecentErrors());
        model.addAttribute("recentActivities", adminDashboardServiceImpl.getRecentActivityLogs());
        return "admin-dashboard";
    }

    @GetMapping("/searchBench")
    public String searchBench(@RequestParam(value = "status", required = false) Boolean status,
                              Model model) {
        int activeBenchesCount = adminDashboardServiceImpl.getActiveBenches();
        int totalBenchesCount = adminDashboardServiceImpl.getTotalBenches();

        List<Bench> benches = adminDashboardServiceImpl.searchBenches(status);

        model.addAttribute("activeBenches", activeBenchesCount);
        model.addAttribute("totalBenches", totalBenchesCount);
        model.addAttribute("benches", benches);
        model.addAttribute("status", status);

        return "benches";
    }


}
