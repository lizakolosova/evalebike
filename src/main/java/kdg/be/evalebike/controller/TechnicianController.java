package kdg.be.evalebike.controller;

import kdg.be.evalebike.domain.Admin;
import kdg.be.evalebike.domain.BikeTestExecution;
import kdg.be.evalebike.domain.Customer;
import kdg.be.evalebike.repository.BikeTestExecutionRepository;
import kdg.be.evalebike.repository.TestResultRepository;
import kdg.be.evalebike.service.AdminService;
import kdg.be.evalebike.service.CustomerService;
import kdg.be.evalebike.service.TechnicianService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.*;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.client.RestTemplate;

import java.util.List;

@Controller
@Slf4j
@RequestMapping("/technicians")
public class TechnicianController {

    private final RestTemplate restTemplate = new RestTemplate();
    private final CustomerService customerService;
    private final TechnicianService technicianService;
    private final AdminService adminService;
    private final BikeTestExecutionRepository bikeTestExecutionRepository;
    private final TestResultRepository bikeTestResultRepository;

    public TechnicianController(CustomerService customerService, TechnicianService technicianService, AdminService adminService, BikeTestExecutionRepository bikeTestExecutionRepository, TestResultRepository bikeTestResultRepository) {
        this.customerService = customerService;
        this.technicianService = technicianService;
        this.adminService = adminService;
        this.bikeTestExecutionRepository=bikeTestExecutionRepository;
        this.bikeTestResultRepository=bikeTestResultRepository;
    }

    @GetMapping("/main-page")
    public String homePage() {
        return "technician/main-page";
    }

    @GetMapping("/user")
    public String userPage() {
        return "technician/user";
    }

    @GetMapping("/add-user")
    public String addUsersPage() {
        return "technician/add-user-details";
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
            return "test-page"; // Render the HTML page
        } catch (Exception e) {
            model.addAttribute("error", "Error fetching the data: " + e.getMessage());
            return "test-page"; // Render the page with an error message
        }
    }


    @GetMapping("/loading")
    public String showLoadingPage() {
        return "loading-test"; // Returns the HTML page
    }


    /*@GetMapping("/testpage")
    @Transactional
    public String showTestPage(Model m) {
        List<Customer> customers = customerService.getAllCustomers();

        if (!customers.isEmpty()) {
            Customer customer = customers.getLast();
            Bike latestBike = customer.getBikes().get(0);
            m.addAttribute("customers", customers);
            m.addAttribute("customer", customer);
            m.addAttribute("bike", latestBike);
        }

        return "bt_testPage";
    }


   /* @Transactional
    @PostMapping("/bt_runTest")
    public String runTestPage(@RequestParam String customerName,
                              @RequestParam String customerEmail,
                              @RequestParam String bikeBrand,
                              @RequestParam String bikeMotorType,
                              Model m) {

        Customer customer = new Customer(customerName, customerEmail, "rndom", rrrrrr, "-1");
        Bike bike = new Bike(bikeBrand, bikeMotorType, "gmod", customer);
        m.addAttribute("customer", customer);
        m.addAttribute("bike", bike);

        return "bt_runTest";
    }*/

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
}