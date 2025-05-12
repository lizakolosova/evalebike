package kdg.be.evalebike.controller;

import kdg.be.evalebike.domain.Bench;
import kdg.be.evalebike.service.implementation.AdminDashboardServiceImpl;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.ModelAndView;

import java.util.List;

@Controller
@RequestMapping("/admins")
public class AdminDashboardController {

    private final AdminDashboardServiceImpl adminDashboardServiceImpl;

    public AdminDashboardController(AdminDashboardServiceImpl adminDashboardServiceImpl) {
        this.adminDashboardServiceImpl = adminDashboardServiceImpl;
    }

    @GetMapping("/dashboard")
    public ModelAndView adminDashboard() {
        ModelAndView modelAndView = new ModelAndView("admin/admin-dashboard");
        modelAndView.addObject("activeBenches", adminDashboardServiceImpl.getActiveBenches());
        modelAndView.addObject("totalBenches", adminDashboardServiceImpl.getTotalBenches());
        modelAndView.addObject("recentErrors", adminDashboardServiceImpl.getRecentErrors());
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
}
