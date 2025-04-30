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
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.User;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.ModelAndView;

import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/customers")
@Transactional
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

    @GetMapping("/addUser")
    public String addUsersPage() {
        return "/technician/add-user-details";
    }

    @GetMapping("/register")
    public String showRegisterPage(Model model) {
        model.addAttribute("technicians", technicianService.getAllTechnicians());
        return "technician/register-customer";
    }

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

    @GetMapping("/test-detail")
    public String getLatestTest(){
        BikeTestExecution latest = testExecutionService.getLatestTest();
        return latest==null ? "redirect:/customers/customer-dashboard" : "redirect:/customers/test-detail/" + latest.getId();
    }

    @GetMapping("/test-detail/{id}")
    public String getTest(@PathVariable(required = false) Integer id, Model m) {
        BikeTestExecution execution = testExecutionService.findByIdWithDetails(id);

        if (execution == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Test not found for ID: " + id);
        }
        Bike bike = execution.getBike();
        String username = ((User) SecurityContextHolder.getContext().getAuthentication().getPrincipal()).getUsername();
        if(!bike.getCustomer().getEmail().equals(username)){
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Access not allowed");
        }

        m.addAttribute("bikeBrand",bike.getBrand());
        m.addAttribute("bikeType",bike.getMotorType());
        String formattedDate = execution.getExecutedAt().format(DateTimeFormatter.ofPattern("dd MMM yyyy"));
        m.addAttribute("date", formattedDate);
        //hardcoded stuff here(once we get more clarifications that's when we'll dynamically determine the rating etcetc)
        m.addAttribute("rating", "A");
        Map<String, Boolean> testResults = new LinkedHashMap<>();
        testResults.put("Battery Capacity Test", true);
        testResults.put("Brake Test", false);
        testResults.put("Lighting Test", true);
        testResults.put("Tire Quality Test", true);
        testResults.put("Full Power Test", false);
        m.addAttribute("testResults", testResults);
        return "customer/test-details";
    }

    @GetMapping("/history-test")
    public String viewTestHistory(Authentication authentication, Model model) {
        String username = authentication.getName();

        List<Map<String, Object>> history = customerService.getTestHistoryForCustomer(username);

        Optional<Customer> customer = customerService.getCustomerByEmail(username);
        if(customer.isEmpty())return "customer/customer-dashboard";//pretty sure its not necessary because that customer will always exist? but ill put this check anyways

        List<Bike> bikes = bikeService.getBikesByCustomerId(customer.get().getId());
        Set<String> brands = bikes.stream().map(Bike::getBrand).collect(Collectors.toSet());

        model.addAttribute("testHistory", history);
        model.addAttribute("bikeOptions", bikes);
        model.addAttribute("brandOptions", brands);

        return "customer/history-testResults";
    }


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
                    mav.addObject("bike", bikes.getLast()); //continue edo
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

    @GetMapping("/update")
    public ModelAndView updateUserForm(@AuthenticationPrincipal CustomUserDetails userDetails) {
        ModelAndView modelAndView = new ModelAndView("customer/update-customer");
        modelAndView.addObject("customerId", userDetails.getId());
        return modelAndView;
    }
}
