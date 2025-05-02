package kdg.be.evalebike.controller;

import kdg.be.evalebike.controller.viewmodel.BikesViewModel;
import kdg.be.evalebike.controller.viewmodel.CustomersViewModel;
import kdg.be.evalebike.domain.Bike;
import kdg.be.evalebike.domain.BikeTestCriteria;
import kdg.be.evalebike.domain.BikeTestExecution;
import kdg.be.evalebike.domain.Customer;
import kdg.be.evalebike.repository.BikeTestExecutionRepository;
import kdg.be.evalebike.security.CustomUserDetails;
import kdg.be.evalebike.service.*;
import kdg.be.evalebike.webapi.dto.test.TestResultDTO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.*;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.servlet.ModelAndView;

import java.util.List;
import java.util.Map;

@Controller
@Slf4j
@RequestMapping("/technicians")
public class TechnicianController {

    private final RestTemplate restTemplate = new RestTemplate();
    private final CustomerService customerService;
    private final BikeTestExecutionRepository bikeTestExecutionRepository;
    private final BikeService bikeService;
    private final TestExecutionService testExecutionService;
    private final TestCriteriaService testCriteriaService;
    private final TestApiService testApiService;

    public TechnicianController(CustomerService customerService, BikeTestExecutionRepository bikeTestExecutionRepository, BikeService bikeService, TestExecutionService testExecutionService, TestCriteriaService testCriteriaService, TestApiService testApiService) {
        this.customerService = customerService;
        this.bikeTestExecutionRepository = bikeTestExecutionRepository;
        this.bikeService = bikeService;
        this.testExecutionService = testExecutionService;
        this.testCriteriaService = testCriteriaService;
        this.testApiService=testApiService;
    }


    @GetMapping("/main-page")
    public String homePage() {
        return "technician/main-page";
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
        modelAndView.addObject("customerId", customerId);
        return modelAndView;
    }


    @GetMapping("/add-user")
    public String addUserPage() {
        return "technician/add-user-details";
    }


    @GetMapping("/customers/{customerId}/add-bike")
    public ModelAndView addBikePage(@PathVariable Integer customerId) {
        final ModelAndView modelAndView = new ModelAndView("technician/add-bike-details");
        modelAndView.addObject("customerId", customerId);
        return modelAndView;
    }

    @GetMapping("/checklist/{id}")
    public String checkListPage() {
        return "technician/checklist";
    }

    @GetMapping("/run-test/{id}")
    public String runTestPage() {
        return "technician/test/run-test";
    }

    @GetMapping("/testPage")
    public String showTestPage(Model model) {
        try {
            Map<String, Object> result = testApiService.getTestCsv();
            if (result.containsKey("error")) {
                model.addAttribute("error", result.get("error"));
            } else {
                model.addAttribute("csvData", result.get("csvData"));
            }
        } catch (Exception e) {
            model.addAttribute("error", "Error fetching the data: " + e.getMessage());
        }
        return "technician/test-page";
    }


    @GetMapping("/loading")
    public String showLoadingPage() {
        return "technician/test/loading-test";
    }

    @GetMapping("/filter")
    public String adminSearch(@RequestParam(required = false) Integer id,
                              @RequestParam(required = false) String name,
                              @RequestParam(required = false) String surname,
                              @RequestParam(required = false) String email,
                              @RequestParam(required = false) Integer technicianId,
                              Model model) {
        List<Customer> filteredCustomers = customerService.filterCustomers(id, name, surname, email, technicianId);
        model.addAttribute("customers", filteredCustomers);
        return "technician/customer-search";
    }

    @GetMapping("/techniciantestresult")
    public String getTechnicianTestResultPage() {
        return "/technician/test/technician-test-result";
    }

    @GetMapping("/history")
    public String getTestHistoryPage(Model model) {
        List<BikeTestExecution> testExecutions = bikeTestExecutionRepository.findExecutions();

        Map<Integer, Customer> customerMap = testExecutionService.getCustomerMapForTestExecutions(testExecutions);
        List<Bike> bikes = testExecutionService.getBikesFromTestExecutions(testExecutions);
        model.addAttribute("testExecutions", testExecutions);
        model.addAttribute("customers", customerMap);
        model.addAttribute("bikes",bikes); //to be used for filtering
        return "/technician/test-history";
    }

    @GetMapping("/completedtest/{id}")
    public String showCompletedTest(@PathVariable Integer id, Model model) {
        model.addAttribute("testId", id);
        return "/technician/test/completedtest";
    }

    @GetMapping("/update")
    public ModelAndView updateUserForm(@AuthenticationPrincipal CustomUserDetails userDetails) {
        ModelAndView modelAndView = new ModelAndView("technician/update-technician");
        modelAndView.addObject("technicianId", userDetails.getId());
        return modelAndView;
    }

    @GetMapping("/executions")
    public String showExecutions(@AuthenticationPrincipal CustomUserDetails userDetails, Model model) {
        List<BikeTestExecution> executions = testExecutionService.getAllExecutionsForLocation(userDetails.getId());
        model.addAttribute("executions", executions);
        return "technician/test/executions";
    }

    @GetMapping("/executions/compare")
    public String compareExecutions(@RequestParam("first") int firstId,
                                    @RequestParam("second") int secondId,
                                    Model model) {

        Map<String, Double> firstAverages = testExecutionService.findResultsAndCalculateAvg(firstId);
        Map<String, Double> secondAverages = testExecutionService.findResultsAndCalculateAvg(secondId);

        model.addAttribute("firstAvg", firstAverages);
        model.addAttribute("secondAvg", secondAverages);

        return "technician/test/compare-executions";
    }

//    @GetMapping("/executions/compare/visual")
//    public String compareVisual(
//            @RequestParam Integer first,
//            @RequestParam Integer second,
//            @RequestParam(required = false) String criteria,
//            Model model) {
//
//        BikeTestExecution exec1 = testExecutionService.getTestResultsForExecution(first);
//        BikeTestExecution exec2 = testExecutionService.getTestResultsForExecution(second);
//
//        List<String> criteriaOptions = testCriteriaService.getAll().stream().map(BikeTestCriteria::getCriteria).toList(); // e.g. ["Speed", "Power", ...]
//
//        if (criteria == null && !criteriaOptions.isEmpty()) {
//            criteria = criteriaOptions.getFirst(); // default
//        }
//
//        List<TestResultDTO> results1 = resultService.getResultsOverTime(exec1, criteria);
//        List<TestResultDTO> results2 = resultService.getResultsOverTime(exec2, criteria);
//
//        model.addAttribute("criteriaOptions", criteriaOptions);
//        model.addAttribute("selectedCriteria", criteria);
//        model.addAttribute("results1", results1);
//        model.addAttribute("results2", results2);
//
//        return "technician/test/compare-visuals";
//    }
}