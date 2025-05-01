package kdg.be.evalebike.controller;

import kdg.be.evalebike.controller.viewmodel.BikesViewModel;
import kdg.be.evalebike.controller.viewmodel.CustomersViewModel;
import kdg.be.evalebike.domain.BikeTestExecution;
import kdg.be.evalebike.domain.Customer;
import kdg.be.evalebike.repository.BikeTestExecutionRepository;
import kdg.be.evalebike.security.CustomUserDetails;
import kdg.be.evalebike.service.BikeService;
import kdg.be.evalebike.service.CustomerService;
import kdg.be.evalebike.service.TestExecutionService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.*;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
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

    public TechnicianController(CustomerService customerService, BikeTestExecutionRepository bikeTestExecutionRepository, BikeService bikeService, TestExecutionService testExecutionService) {
        this.customerService = customerService;
        this.bikeTestExecutionRepository = bikeTestExecutionRepository;
        this.bikeService = bikeService;
        this.testExecutionService = testExecutionService;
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
        return "technician/run-test";
    }

    @GetMapping("/testPage")
    public String showTestPage(Model model) {
        try {
            // Step 1: Get the test ID from the /api/get-test-id endpoint
            String testIdUrl = "http://localhost:8080/api/get-test-id"; // Replace with actual URL
            HttpHeaders headers = new HttpHeaders();
            String x_KEY = "37bf9b6d-506d-477d-822d-31f794bb297a";
            headers.set("X-Api-Key", x_KEY); // Set API key in header
            HttpEntity<Void> request = new HttpEntity<>(headers);
            ResponseEntity<String> response = restTemplate.exchange(testIdUrl, HttpMethod.GET, request, String.class);
            log.info("Response from API: {}", response.getBody());
            // Render the page with an error message
            if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
                String testId = response.getBody(); // Extract the test ID

                // Step 2: Fetch the CSV report from GMOD API using the test ID
                String API_URL = "https://testbench.raoul.dev/api/test";
                String url = API_URL + "/" + testId + "/report";
                ResponseEntity<String> csvResponse = restTemplate.exchange(url, HttpMethod.GET, request, String.class);
                log.info("Response from API part 2: {}", csvResponse.getBody());
                // Render the page with an error message
                if (csvResponse.getStatusCode() == HttpStatus.OK) {
                    String csvData = csvResponse.getBody();
                    model.addAttribute("csvData", csvData); // Pass CSV data to the view
                } else {
                    model.addAttribute("error", "Failed to fetch the CSV report.");
                }
            } else {
                model.addAttribute("error", "Failed to get test ID.");
            }
            return "technician/test-page"; // Render the HTML page
        } catch (Exception e) {
            model.addAttribute("error", "Error fetching the data: " + e.getMessage());
            return "technician/test-page"; // Render the page with an error message
        }
    } //Yiannis and Ervin should change itttttt


    @GetMapping("/loading")
    public String showLoadingPage() {
        return "technician/loading-test"; // Returns the HTML page
    }

    //As an administrator, I want to be able to go to the user page and search a user using filters so that I can easily find any user, no matter if they are a technician or a customer.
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
        return "/technician/technician-test-result";
    }

    @GetMapping("/history")
    public String getTestHistoryPage(Model model) {
        List<BikeTestExecution> testExecutions = bikeTestExecutionRepository.findExecutions();
        model.addAttribute("testExecutions", testExecutions);
        return "/technician/test-history";
    }

    @GetMapping("/completedtest/{id}")
    public String showCompletedTest(@PathVariable Integer id, Model model) {
        model.addAttribute("testId", id);
        return "/technician/completedtest";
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
        return "technician/executions";
    }
    @GetMapping("/executions/compare")
    public String compareExecutions(@RequestParam("first") int firstId,
                                    @RequestParam("second") int secondId,
                                    Model model) {

        Map<String, Double> firstAverages = testExecutionService.findResultsAndCalculateAvg(firstId);
        Map<String, Double> secondAverages = testExecutionService.findResultsAndCalculateAvg(secondId);

        model.addAttribute("firstAvg", firstAverages);
        model.addAttribute("secondAvg", secondAverages);

        return "technician/compare-executions";
    }


}