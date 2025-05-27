package kdg.be.evalebike.controller;

import kdg.be.evalebike.controller.viewmodel.*;
import kdg.be.evalebike.domain.BikeTestExecution;
import kdg.be.evalebike.domain.Customer;
import kdg.be.evalebike.domain.Technician;
import kdg.be.evalebike.security.CustomUserDetails;
import kdg.be.evalebike.service.BikeService;
import kdg.be.evalebike.service.CustomerService;
import kdg.be.evalebike.service.TestApiService;
import kdg.be.evalebike.service.TestExecutionService;
import kdg.be.evalebike.service.implementation.TechnicianServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.ModelAndView;

import java.util.List;
import java.util.Map;

@Controller
@Slf4j
@RequestMapping("/technicians")
public class TechnicianController {

    private final CustomerService customerService;
    private final TestExecutionService testExecutionService;
    private final BikeService bikeService;
    private final TestApiService testApiService;
    private final TechnicianServiceImpl technicianService;

    public TechnicianController(CustomerService customerService, BikeService bikeService, TestExecutionService testExecutionService
            , TestApiService testApiService, TechnicianServiceImpl technicianService) {
        this.customerService = customerService;
        this.bikeService=bikeService;
        this.testExecutionService=testExecutionService;
        this.testApiService=testApiService;
        this.technicianService = technicianService;
    }

    @GetMapping("/main-page")
    public ModelAndView homePage(@AuthenticationPrincipal CustomUserDetails userDetails) {
        //        BikeTestExecution execution = testExecutionService.getLatestTestForTechnician(userDetails.getId());
//        modelAndView.addObject("testId", execution.getId());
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
    @Transactional
    public ModelAndView getAccount(@AuthenticationPrincipal CustomUserDetails customUserDetails) {
        var mav = new ModelAndView("technician/technician-overview");
        Technician technician = technicianService.getTechnician(customUserDetails.getId());
        mav.addObject("technician", technician);
        return mav;
    }


    @GetMapping("/add-user")
    public String addUserPage() {
        return "technician/add-user-detailsX";
    }


    @GetMapping("/customers/{customerId}/add-bike")
    public ModelAndView addBikePage(@PathVariable Integer customerId) {
        final ModelAndView modelAndView = new ModelAndView("technician/add-bike-detailsX");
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
    public ModelAndView showTestPage() {
        ModelAndView modelAndView = new ModelAndView("technician/test-page");
        try {
            Map<String, Object> result = testApiService.getTestCsv();
            if (result.containsKey("error")) {
                modelAndView.addObject("error", result.get("error"));
            } else {
                modelAndView.addObject("csvData", result.get("csvData"));
            }
        } catch (Exception e) {
            modelAndView.addObject("error", "Error fetching the data: " + e.getMessage());
        }
        return modelAndView;
    }


    @GetMapping("/loading")
    public String showLoadingPage() {
        return "technician/loading-test";
    }

    @GetMapping("/filter")
    public ModelAndView adminSearch(@RequestParam(required = false) Integer id,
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
        ModelAndView modelAndView = new ModelAndView("/technician/test-history");
        List<BikeTestExecution> executions = testExecutionService.getAllExecutionsForLocation(userDetails.getId(), brand, type);

        modelAndView.addObject("testExecutions", executions);

        modelAndView.addObject("brandOptions", bikeService.getBrandsForTechnician(userDetails.getId()));
        modelAndView.addObject("bikeOptions", bikeService.getMotorTypesByTechnicianId(userDetails.getId()));
        return modelAndView;
    }

    @GetMapping("/completedtest/{id}")
    public ModelAndView showCompletedTest(@PathVariable Integer id) {
        ModelAndView modelAndView = new ModelAndView("technician/completedtest");
        modelAndView.addObject("testId", id);
        return modelAndView;
    }

    @GetMapping("/update")
    public ModelAndView updateUserForm(@AuthenticationPrincipal CustomUserDetails userDetails) {
        ModelAndView modelAndView = new ModelAndView("technician/update-technician");
        modelAndView.addObject("technicianId", userDetails.getId());
        return modelAndView;
    }

    @GetMapping("/executions/compare")
    public ModelAndView compareExecutions(@RequestParam("first") int firstId,
                                    @RequestParam("second") int secondId) {
        ModelAndView modelAndView = new ModelAndView("technician/compare-tests");
        Map<String, Map<String, Double>> firstAverages = testExecutionService.findResultsAndCalculateStats(firstId);
        Map<String, Map<String, Double>>  secondAverages = testExecutionService.findResultsAndCalculateStats(secondId);

        modelAndView.addObject("firstAvg", firstAverages);
        modelAndView.addObject("secondAvg", secondAverages);

        return modelAndView;
    }

    @GetMapping("/executions/compare/visual")
    public ModelAndView compareExecutionVisuals(@RequestParam("first") int firstId,
                                          @RequestParam("second") int secondId) {
        ModelAndView modelAndView = new ModelAndView("technician/compare-tests-visual");
        modelAndView.addObject("FirstTestId", firstId);
        modelAndView.addObject("SecondTestId", secondId);
        return modelAndView;
    }

    @GetMapping("/completed-test/{id}/pdf")
    public ResponseEntity<byte[]> exportTechnicianTestToPdf(@PathVariable Integer id,
                                                            @AuthenticationPrincipal CustomUserDetails userDetails) {

        BikeTestExecution execution = testExecutionService.findByIdWithDetails(id);

        if (execution == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Test not found");
        }

        byte[] pdfBytes = technicianService.exportTestToPdf(id);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_PDF);
        headers.setContentDispositionFormData("attachment",
                "technician-test-results-" + id + ".pdf");

        return new ResponseEntity<>(pdfBytes, headers, HttpStatus.OK);  }

}