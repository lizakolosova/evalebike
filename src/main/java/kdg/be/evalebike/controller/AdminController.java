//package kdg.be.evalebike.controller;
//
//import kdg.be.evalebike.domain.Admin;
//import kdg.be.evalebike.service.AdminService;
//import org.slf4j.Logger;
//import org.slf4j.LoggerFactory;
//import org.springframework.stereotype.Controller;
//import org.springframework.ui.Model;
//import org.springframework.web.bind.annotation.GetMapping;
//import org.springframework.web.bind.annotation.RequestMapping;
//import org.springframework.web.bind.annotation.RequestParam;
//
//import java.util.List;
//
//@Controller
//@RequestMapping("/admins")
//public class AdminController {
//
//    private final AdminService adminService;
//
//    public AdminController(AdminService adminService) {
//        this.adminService = adminService;
//    }
//
//    @GetMapping()
//    public String getAdmins(Model model) {
//        List<Admin> admins = adminService.findAllAdmins();
//        model.addAttribute("admins", admins);
//        return "admin/admin-list";
//    }
//    @GetMapping("/add-admin")
//    public String addAdminPage() {
//        return "admin/add-admin";
//    }
//}