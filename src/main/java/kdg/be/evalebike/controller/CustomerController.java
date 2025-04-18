package kdg.be.evalebike.controller;

import kdg.be.evalebike.controller.viewmodel.BikeViewModel;
import kdg.be.evalebike.controller.viewmodel.CustomerViewModel;
import kdg.be.evalebike.domain.Bike;
import kdg.be.evalebike.domain.Customer;
import kdg.be.evalebike.service.CustomerService;
import kdg.be.evalebike.service.TechnicianService;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.User;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@Controller
@RequestMapping("/customers")
public class CustomerController {

    private final CustomerService customerService;

    private final TechnicianService technicianService;

    public CustomerController(CustomerService customerService, TechnicianService technicianService) {
        this.customerService = customerService;
        this.technicianService = technicianService;
    }

    @GetMapping("/addUser")
    public String addUsersPage() {
        return "/technician/add-user-details";
    }

    @GetMapping("/register")
    public String showRegisterPage(Model model) {
        model.addAttribute("technicians", technicianService.getAllTechnicians());
        return "register-customer";
    }

    @Transactional
    @GetMapping("/main-page")
    public ModelAndView homePage() {
        var mav = new ModelAndView("customer/customer-dashboard");

        try {
            String username = ((User) SecurityContextHolder.getContext().getAuthentication().getPrincipal()).getUsername();
            Optional<Customer> optionalCustomer = customerService.getCustomerByEmail(username);

            if (optionalCustomer.isPresent()) {
                Customer customer = optionalCustomer.get();
                mav.addObject("customer", CustomerViewModel.fromCustomer(customer));

            } else {
                mav.setViewName("error");
                mav.addObject("errorMessage", "Customer not found.");
            }
        } catch (Exception ex) {
            mav.setViewName("error");
            mav.addObject("errorMessage", "Error loading customer details.");
        }

        return mav;
    }

    @GetMapping("/latest-test")
    public String getTestResult() {
        return "customer/latest-testResult";
    }

    @GetMapping("/history-test")
    public String viewTestHistory(Authentication authentication, Model model) {
        String username = authentication.getName(); // customer's email
        List<Map<String, Object>> history = customerService.getTestHistoryForCustomer(username);
        model.addAttribute("testHistory", history);
        return "customer/history-testResults";
    }

    @Transactional
    @GetMapping("/account")
    public ModelAndView getAccount() {

        var mav = new ModelAndView("customer/account-overview");

        try {
            String username = ((User) SecurityContextHolder.getContext().getAuthentication().getPrincipal()).getUsername();
            Optional<Customer> optionalCustomer = customerService.getCustomerByEmail(username);

            if (optionalCustomer.isPresent()) {
                Customer customer = optionalCustomer.get();
                mav.addObject("customer", CustomerViewModel.fromCustomer(customer));

                List<BikeViewModel> bikes = customer.getBikes().stream()
                        .map(BikeViewModel::fromBike)
                        .toList();

                if (!bikes.isEmpty()) {
                    mav.addObject("bike", bikes.getLast());
                } else {
                    mav.addObject("bike", null);
                }

            } else {
                mav.setViewName("error");
                mav.addObject("errorMessage", "Customer not found.");
            }
        } catch (Exception ex) {
            mav.setViewName("error");
            mav.addObject("errorMessage", "Error loading customer details.");
        }

        return mav;

    }


}
