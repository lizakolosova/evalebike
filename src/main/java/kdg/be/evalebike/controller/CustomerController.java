package kdg.be.evalebike.controller;

import kdg.be.evalebike.service.DTO.CustomerBikeDTO;
import kdg.be.evalebike.service.CustomerService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/customer")
public class CustomerController {

    //private final CustomerService customerService;

    public CustomerController(){}//(CustomerService customerService){
      //  this.customerService=customerService;
   // }

    @GetMapping("/addUser")
    public String addUsersPage() {
        return "bt_addUserDetails";
    }
}
