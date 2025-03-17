package kdg.be.evalebike.controller;

import kdg.be.evalebike.service.implementation.TechnicianServiceImpl;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class TechnicianController {

    private static final Logger logger = LoggerFactory.getLogger(TechnicianController.class);

    private final TechnicianServiceImpl technicianServiceImp;

    public TechnicianController(TechnicianServiceImpl technicianServiceImp) {
        this.technicianServiceImp = technicianServiceImp;
    }

    @GetMapping("/bt_dashboard")
    public String homePage() {
        return "technician/bt_mainPage";
    }

    @GetMapping("/bt_user")
    public String userPage() {
        return "technician/bt_user";
    }

    @GetMapping("/bt_addUserDetails")
    public String addUsersPage() {
        return "technician/bt_addUserDetails";
    }

    @GetMapping("/bt_checkList")
    public String checkListPage() {
        return "technician/bt_checkList";
    }

    @GetMapping("/bt_runTest")
    public String runTestPage() {
        return "bt_runTest";
    }





}
