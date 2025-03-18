package kdg.be.evalebike.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/customers")
public class CustomerController {

    //private final CustomerService customerService;

    public CustomerController(){}//(CustomerService customerService){
      //  this.customerService=customerService;
   // }

    @GetMapping("/addUser")
    public String addUsersPage() {
        return "/technician/add-user-details";
    }
}
