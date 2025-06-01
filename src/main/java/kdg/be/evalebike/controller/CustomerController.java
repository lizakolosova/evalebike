package kdg.be.evalebike.controller;

import kdg.be.evalebike.controller.viewmodel.BikeViewModel;
import kdg.be.evalebike.controller.viewmodel.CustomerViewModel;
import kdg.be.evalebike.controller.viewmodel.CustomerWithBikesViewModel;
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
    public ModelAndView showRegisterPage() {
        ModelAndView modelAndView = new ModelAndView("technician/register-customer");
        return modelAndView;
    }

    @GetMapping("/main-page")
    public ModelAndView homePage(@AuthenticationPrincipal CustomUserDetails customUserDetails) {
        var mav = new ModelAndView("customer/customer-dashboard");
        mav.addObject("customer", CustomerViewModel.fromCustomer(customerService.getCustomerByEmail(customUserDetails.getUsername())));
        return mav;
    }

    @GetMapping("/test-detail")
    public String getLatestTest(@AuthenticationPrincipal CustomUserDetails userDetails) {
        BikeTestExecution latest = testExecutionService.getLatestTest(userDetails.getUsername());
        if (latest != null) {
            return "redirect:/customers/test-detail/" + latest.getId();
        } else {
            return "redirect:/customers/test-detail/no-tests";
        }
    }

    @GetMapping("/test-detail/no-tests")
    public ModelAndView showNoTestsPage() {
        ModelAndView modelAndView = new ModelAndView( "customer/test-details");
        modelAndView.addObject("noTests", true);
        return modelAndView;
    }


    @GetMapping("/test-detail/{id}")
    public ModelAndView getTest(@PathVariable Integer id, @AuthenticationPrincipal CustomUserDetails userDetails) {
        ModelAndView modelAndView = new ModelAndView( "customer/test-details");
        BikeTestExecution execution = testExecutionService.findByIdWithDetails(id);

        if (execution == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Test not found(id): " + id);
        }

        String username = userDetails.getUsername();
        if (!execution.getBike().getCustomer().getEmail().equals(username)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Access not allowed");
        }

        Map<String, Object> viewData = testExecutionService.getCustomerTestDetails(execution);
        modelAndView.addAllObjects(viewData);
        return modelAndView;
    }


    @GetMapping("/history-test")
    public ModelAndView viewTestHistory(Authentication authentication) {
        ModelAndView mav = new ModelAndView("customer/history-test-results");
        List<Map<String, Object>> history = customerService.getTestHistoryForCustomer(authentication.getName());
        Customer customer = customerService.getCustomerByEmail(authentication.getName());

        mav.addObject("testHistory", history);
        mav.addObject("bikeOptions", bikeService.getBikesByCustomerId(customer.getId()));
        mav.addObject("brandOptions", bikeService.getBrands(customer.getId()));

        return mav;
    }


    @GetMapping("/account")
    public ModelAndView getAccount(@AuthenticationPrincipal CustomUserDetails customUserDetails) {

        var mav = new ModelAndView("customer/account-overview");
        Customer customer = customerService.getCustomerByEmailWithBikes(customUserDetails.getUsername());
        mav.addObject("customer", CustomerWithBikesViewModel.fromCustomer(customer));
        List<BikeViewModel> bikes = customer.getBikes().stream()
                .map(BikeViewModel::fromBike)
                .toList();
        if (!bikes.isEmpty()) {
            mav.addObject("bike", getLastBike(bikes));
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
    @GetMapping("/compare-tests")
    public ModelAndView compareExecutions(@RequestParam Integer first, @RequestParam Integer second,
                                          @AuthenticationPrincipal CustomUserDetails userDetails) {

        ModelAndView modelAndView = new ModelAndView("customer/test-comparison");
        BikeTestExecution test1 = testExecutionService.findByIdWithDetails(first);
        BikeTestExecution test2 = testExecutionService.findByIdWithDetails(second);

        String email = userDetails.getUsername();

        // Verify both tests belong to the logged-in customer
        if (!test1.getBike().getCustomer().getEmail().equals(email) ||
                !test2.getBike().getCustomer().getEmail().equals(email)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Access denied to test(s)");
        }

        Map<String, Object> details1 = testExecutionService.getCustomerTestDetails(test1);
        Map<String, Object> details2 = testExecutionService.getCustomerTestDetails(test2);

        modelAndView.addObject("test1", details1);
        modelAndView.addObject("test2", details2);

        return modelAndView;
    }
}
