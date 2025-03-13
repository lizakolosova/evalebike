package kdg.be.evalebike.controller;

import kdg.be.evalebike.domain.Bike;
import kdg.be.evalebike.domain.Customer;
import kdg.be.evalebike.service.BikeService;
import kdg.be.evalebike.service.CustomerService;
import kdg.be.evalebike.service.implementation.CustomerServiceImpl;
import kdg.be.evalebike.service.implementation.TechnicianServiceImpl;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@Controller
@RequestMapping("/technicians")
public class TechnicianController {

    private static final Logger logger = LoggerFactory.getLogger(TechnicianController.class);

   // private final TechnicianServiceImpl technicianServiceImp;
   // private final CustomerService customerService;
//    private final BikeService bikeService;

   /* public TechnicianController(TechnicianServiceImpl technicianServiceImp, CustomerService serCs, BikeService bikeService) {
        this.technicianServiceImp = technicianServiceImp;
        this.customerService=serCs;
        this.bikeService=bikeService;
    }*/
    public TechnicianController(){}

    @GetMapping("/dashboard")
    public String homePage() {
        return "bt_mainPage";
    }

    @GetMapping("/user")
    public String userPage() {
        return "bt_user";
    }

    @GetMapping("/checklist")
    public String checkListPage() {
        return "bt_checkList";
    }

    @GetMapping("/runtest")
    @Transactional
    public String runTestPage(Model m) {
        return "bt_runTest";
    }

    @GetMapping("/testpage")
    public String showTestPage() {
        return "bt_testPage"; // Returns the HTML page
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
