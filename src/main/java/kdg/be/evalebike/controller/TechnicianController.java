package kdg.be.evalebike.controller;

import kdg.be.evalebike.controller.viewmodel.*;
import kdg.be.evalebike.domain.Bike;
import kdg.be.evalebike.domain.BikeFunctionalCheck;
import kdg.be.evalebike.domain.BikeTestExecution;
import kdg.be.evalebike.domain.Customer;
import kdg.be.evalebike.security.CustomUserDetails;
import kdg.be.evalebike.service.*;
import kdg.be.evalebike.service.implementation.TechnicianServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.view.RedirectView;

import java.util.List;
import java.util.Map;

@Controller
@Slf4j
@RequestMapping("/technicians")
public class TechnicianController {

    private final CustomerService customerService;
    private final TestExecutionService testExecutionService;
    private final BikeService bikeService;
    private final TestService testService;
    private final TechnicianServiceImpl technicianService;
    private final BikeFunctionalCheckService bikeFunctionalCheckService;


    public TechnicianController(CustomerService customerService, TestExecutionService testExecutionService, BikeService bikeService, TestService testService, TechnicianServiceImpl technicianService, BikeFunctionalCheckService bikeFunctionalCheckService) {
        this.customerService = customerService;
        this.testExecutionService = testExecutionService;
        this.bikeService = bikeService;
        this.testService = testService;
        this.technicianService = technicianService;
        this.bikeFunctionalCheckService = bikeFunctionalCheckService;
    }

    @GetMapping("/main-page")
    public ModelAndView homePage() {
        return new ModelAndView("technician/main-page");
    }

    @GetMapping("/customer")
    public ModelAndView userPage() {
        final ModelAndView modelAndView = new ModelAndView("technician/add-or-select-customer");
        modelAndView.addObject("customers", CustomersViewModel.from(customerService.getAllCustomers()));
        return modelAndView;
    }

    @GetMapping("/{customerId}/bike")
    public ModelAndView bikePage(@PathVariable Integer customerId) {
        final ModelAndView modelAndView = new ModelAndView("technician/add-or-select-bike");
        modelAndView.addObject("bikes", BikesViewModel.from(bikeService.getBikesByCustomerId(customerId)));
        modelAndView.addObject("bike", BikesViewModel.from(bikeService.getAllBikes()));
        modelAndView.addObject("customerId", customerId);
        return modelAndView;
    }

    @GetMapping("/account")
    public ModelAndView getAccount(@AuthenticationPrincipal CustomUserDetails customUserDetails) {
        var mav = new ModelAndView("technician/technician-overview");
        mav.addObject("technician", technicianService.getTechnician(customUserDetails.getId()));
        return mav;
    }

    @GetMapping("/checklist/{id}")
    public String checkListPage(@PathVariable String id) {
        return "technician/checklist";
    }

    @GetMapping("/run-test/{id}")
    public String runTestPage(@PathVariable String id) {
        return "technician/run-test";
    }


    @GetMapping("/loading/{testExecutionId}")
    public String showLoadingPage(@PathVariable Integer testExecutionId, Model model) {
        model.addAttribute("testExecutionId", testExecutionId);
        return "technician/loading-test";
    }

    @GetMapping("/testPage/{testExecutionId}")
    public String showTestPage(@PathVariable Integer testExecutionId, Model model) {
        model.addAttribute("testExecutionId", testExecutionId);
        return "technician/test-page";
    }


    @GetMapping("/filter")
    public ModelAndView technicianSearch(@RequestParam(required = false) Integer id,
                              @RequestParam(required = false) String name,
                              @RequestParam(required = false) String surname,
                              @RequestParam(required = false) String email,
                              @RequestParam(required = false) Integer technicianId) {
        ModelAndView modelAndView = new ModelAndView("technician/customer-search");
        List<Customer> filteredCustomers = customerService.filterCustomers(id, name, surname, email, technicianId);
        modelAndView.addObject("customers", filteredCustomers);
        return modelAndView;
    }

    @GetMapping("/techniciantestresult")
    public String getTechnicianTestResultPage() {
        return "/technician/technician-test-result";
    }

    @GetMapping("/history")
    public ModelAndView getTestHistoryPage(@AuthenticationPrincipal CustomUserDetails userDetails,
                                     @RequestParam(required = false) String brand,
                                     @RequestParam(required = false) String type) {
        ModelAndView modelAndView = new ModelAndView("test/test-history");
        List<BikeTestExecution> executions = testExecutionService.getAllExecutionsForLocation(userDetails.getId(), brand, type);

        modelAndView.addObject("testExecutions", executions);

        modelAndView.addObject("brandOptions", bikeService.getBrandsForTechnician(userDetails.getId()));
        modelAndView.addObject("bikeOptions", bikeService.getMotorTypesByTechnicianId(userDetails.getId()));
        return modelAndView;
    }

    @GetMapping("/test-detail")
    public String getLatestTest(@AuthenticationPrincipal CustomUserDetails userDetails) {
        int technicianId = userDetails.getId();
        log.error("Getting latest test for technician with ID: {}", technicianId);

        BikeTestExecution latest = testExecutionService.getLatestTestForTechnician(technicianId);

        if (latest == null) {
            log.error("No tests found → redirecting to /tests/no-tests");
            return "redirect:/tests/no-tests";
        }

        log.info("Found test with ID: {}", latest.getId());
        return "redirect:/tests/" + latest.getId();
    }


    @GetMapping("/update")
    public ModelAndView updateUserForm(@AuthenticationPrincipal CustomUserDetails userDetails) {
        ModelAndView modelAndView = new ModelAndView("technician/update-technician");
        modelAndView.addObject("technicianId", userDetails.getId());
        return modelAndView;
    }

    @GetMapping("/check/{id}")
    public ModelAndView showCheckPage(@PathVariable("id") Integer bikeId) {
        ModelAndView mav = new ModelAndView("technician/check-page");

        BikeFunctionalCheck check = bikeFunctionalCheckService.
        findLatestCheck(bikeId);
        mav.addObject("latestCheck", check);
        return mav;
    }

    @GetMapping("/visuals/{id}")
    public ModelAndView showVisualsPage(@PathVariable("id") Integer bikeId) {
        ModelAndView mav = new ModelAndView("technician/visuals-page");
        Bike bikeOptional = bikeService.findByID(bikeId);
        if (bikeOptional != null) {
            mav.addObject("bike", bikeOptional); //<--- maybe fetch instead of putting it in model?
        } else {
            return new ModelAndView(new RedirectView("/technicians/dashboard?error=bikeNotFound"));
        }
        return mav;
    }

    @GetMapping("/bikes")
    public ModelAndView allbikes() {
        final ModelAndView modelAndView = new ModelAndView("technician/view-or-edit-bikes");
        modelAndView.addObject("bikes", bikeService.getAllBikes());
        return modelAndView;
    }

}