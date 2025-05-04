package kdg.be.evalebike.controller;

import kdg.be.evalebike.controller.viewmodel.BikeViewModel;
import kdg.be.evalebike.controller.viewmodel.CustomerViewModel;
import kdg.be.evalebike.domain.Bike;
import kdg.be.evalebike.domain.BikeTestExecution;
import kdg.be.evalebike.domain.Customer;
import kdg.be.evalebike.security.CustomUserDetails;
import kdg.be.evalebike.service.BikeService;
import kdg.be.evalebike.service.CustomerService;
import kdg.be.evalebike.service.TechnicianService;
import kdg.be.evalebike.service.TestExecutionService;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.ModelAndView;

import java.util.*;

@Controller
@RequestMapping("/customers")
public class CustomerController {

    private final CustomerService customerService;

    private final TechnicianService technicianService;

    private final TestExecutionService testExecutionService;
    private final BikeService bikeService;

    public CustomerController(CustomerService customerService, TechnicianService technicianService, TestExecutionService testExecutionService, BikeService bikeService) {
        this.customerService = customerService;
        this.technicianService = technicianService;
        this.testExecutionService=testExecutionService;
        this.bikeService=bikeService;
    }

    @GetMapping("/register")
    public String showRegisterPage(Model model) {
        model.addAttribute("technicians", technicianService.getAllTechnicians());
        return "technician/register-customer";
    }

    @GetMapping("/main-page")
    @Transactional
    public ModelAndView homePage(@AuthenticationPrincipal CustomUserDetails customUserDetails) {
        var mav = new ModelAndView("customer/customer-dashboard");
        mav.addObject("customer", CustomerViewModel.fromCustomer(customerService.getCustomerByEmail(customUserDetails.getUsername())));
        return mav;
    }

    @GetMapping("/latest-test")
    public String getTestResult() {
        return "customer/latest-testResultX";
    }

    @GetMapping("/test-detail")
    public String getLatestTest(){
        BikeTestExecution latest = testExecutionService.getLatestTest();
        return latest==null ? "redirect:/customers/main-page" : "redirect:/customers/test-detail/" + latest.getId();
    }

    @GetMapping("/test-detail/{id}")
    public String getTest(@PathVariable Integer id, @AuthenticationPrincipal CustomUserDetails userDetails, Model model) {
        BikeTestExecution execution = testExecutionService.findByIdWithDetails(id);

        if (execution == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Test not found(id): " + id);
        }

        String username = userDetails.getUsername();
        if (!execution.getBike().getCustomer().getEmail().equals(username)) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Access not allowed");
        }

        Map<String, Object> viewData = testExecutionService.getCustomerTestDetails(execution);
        model.addAllAttributes(viewData);

        return "customer/test-details";
    }


    @GetMapping("/history-test")
    public String viewTestHistory(Authentication authentication, Model model) {
        List<Map<String, Object>> history = customerService.getTestHistoryForCustomer(authentication.getName());
        Customer customer = customerService.getCustomerByEmail(authentication.getName());

        model.addAttribute("testHistory", history);
        model.addAttribute("bikeOptions", bikeService.getBikesByCustomerId(customer.getId()));
        model.addAttribute("brandOptions", bikeService.getBrands(customer.getId()));

        return "customer/history-testResults";
    }


    @GetMapping("/account")
    @Transactional
    public ModelAndView getAccount(@AuthenticationPrincipal CustomUserDetails customUserDetails) {

        var mav = new ModelAndView("customer/account-overview");
            Customer customer = customerService.getCustomerByEmail(customUserDetails.getUsername());
            mav.addObject("customer", CustomerViewModel.fromCustomer(customer));
            List<BikeViewModel> bikes = customer.getBikes().stream()
                        .map(BikeViewModel::fromBike)
                        .toList();
            if (!bikes.isEmpty()) {
                mav.addObject("bike", getLastBike(bikes)); //continue edo
            } else {
                mav.addObject("bike", null);
            }
        return mav;
    }

    private BikeViewModel getLastBike(List<BikeViewModel> bikes) {
        if(bikes == null || bikes.isEmpty())return null;
        return bikes.get(bikes.toArray().length - 1);
    }

    @GetMapping("/update")
    public ModelAndView updateUserForm(@AuthenticationPrincipal CustomUserDetails userDetails) {
        ModelAndView modelAndView = new ModelAndView("customer/update-customer");
        modelAndView.addObject("customerId", userDetails.getId());
        return modelAndView;
    }
}
