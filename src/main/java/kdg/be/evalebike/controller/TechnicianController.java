package kdg.be.evalebike.controller;

import kdg.be.evalebike.service.implementation.TechnicianServiceImpl;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/technicians")
public class TechnicianController {

    private static final Logger logger = LoggerFactory.getLogger(TechnicianController.class);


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





}
