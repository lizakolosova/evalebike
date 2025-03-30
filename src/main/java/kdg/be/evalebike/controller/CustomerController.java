package kdg.be.evalebike.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/customers")
public class CustomerController {

    @GetMapping("/addUser")
    public String addUsersPage() {
        return "/technician/add-user-details";
    }

    @GetMapping("/register")
    public String showRegisterPage() {
        return "register-customer";
    }

    @GetMapping("/homepage")
    public String showHomePage() {
        return "homepage";
    }
}
