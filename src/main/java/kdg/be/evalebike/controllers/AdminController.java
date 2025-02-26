package kdg.be.evalebike.controllers;

import kdg.be.evalebike.domain.Admin;
import kdg.be.evalebike.service.AdminServiceInt;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@Controller
@RequestMapping("/admins")
public class AdminController {

    private static final Logger logger = LoggerFactory.getLogger(AdminController.class);

    public AdminServiceInt adminService;

    public AdminController(AdminServiceInt serv){
        this.adminService=serv;
    }

    @GetMapping("/delete")
    protected String deleteAdmin(@RequestParam("id") Long id) {
        //4
        return "redirect:/admins";
    }


}
