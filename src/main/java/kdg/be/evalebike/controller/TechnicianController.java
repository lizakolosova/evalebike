package kdg.be.evalebike.controller;

import kdg.be.evalebike.domain.Bike;
import kdg.be.evalebike.domain.Customer;
import kdg.be.evalebike.service.BikeService;
import kdg.be.evalebike.service.CustomerService;
import kdg.be.evalebike.service.implementation.CustomerServiceImpl;
import kdg.be.evalebike.service.implementation.TechnicianServiceImpl;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.*;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.client.RestTemplate;

import java.util.List;

@Controller
@RequestMapping("/technicians")
public class TechnicianController {

    private static final Logger logger = LoggerFactory.getLogger(TechnicianController.class);

    private final RestTemplate restTemplate = new RestTemplate();
    private final String API_URL = "https://testbench.raoul.dev/api/test";
    private final String X_KEY = "37bf9b6d-506d-477d-822d-31f794bb297a";

    // private final TechnicianServiceImpl technicianServiceImp;
    // private final CustomerService customerService;
//    private final BikeService bikeService;

    /* public TechnicianController(TechnicianServiceImpl technicianServiceImp, CustomerService serCs, BikeService bikeService) {
         this.technicianServiceImp = technicianServiceImp;
         this.customerService=serCs;
         this.bikeService=bikeService;
     }*/
    public TechnicianController(){}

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

    @GetMapping("/checklist")
    public String checkListPage() {
        return "technician/checklist";
    }

    @GetMapping("/run-test")
    public String runTestPage() {
        return "technician/run-test";
    }

    @GetMapping("/testPage")
    public String showTestPage(Model model) {
        try {
            // Step 1: Get the test ID from the /api/get-test-id endpoint
            String testIdUrl = "http://localhost:8080/api/get-test-id"; // Replace with actual URL
            HttpHeaders headers = new HttpHeaders();
            headers.set("X-Api-Key", X_KEY); // Set API key in header
            HttpEntity<Void> request = new HttpEntity<>(headers);
            ResponseEntity<String> response = restTemplate.exchange(testIdUrl, HttpMethod.GET, request, String.class);

            if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
                String testId = response.getBody(); // Extract the test ID

                // Step 2: Fetch the CSV report from GMOD API using the test ID
                String url = API_URL + "/" + testId + "/report";
                ResponseEntity<String> csvResponse = restTemplate.exchange(url, HttpMethod.GET, request, String.class);

                if (csvResponse.getStatusCode() == HttpStatus.OK) {
                    String csvData = csvResponse.getBody();
                    model.addAttribute("csvData", csvData); // Pass CSV data to the view
                    return "bt_testPage"; // Render the HTML page
                } else {
                    model.addAttribute("error", "Failed to fetch the CSV report.");
                    return "bt_testPage"; // Render the page with an error message
                }
            } else {
                model.addAttribute("error", "Failed to get test ID.");
                return "bt_testPage"; // Render the page with an error message
            }
        } catch (Exception e) {
            model.addAttribute("error", "Error fetching the data: " + e.getMessage());
            return "bt_testPage"; // Render the page with an error message
        }
    }


    @GetMapping("/loading")
    public String showLoadingPage(Model m) {
        return "bt_loadingTest"; // Returns the HTML page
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
            System.out.println("BIKEEEE: " + latestBike);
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
}