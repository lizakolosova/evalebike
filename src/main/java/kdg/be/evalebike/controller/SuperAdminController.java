package kdg.be.evalebike.controller;

import kdg.be.evalebike.security.CustomUserDetails;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/superadmins")
@Slf4j
public class SuperAdminController {

    @GetMapping("/add-admin")
    public String addAdminPage(Model model, Authentication authentication) {
        CustomUserDetails userDetails = (CustomUserDetails) authentication.getPrincipal();
        int superAdminId = userDetails.getId();
        log.info("Super admin id is {}", superAdminId);
        model.addAttribute("superAdminId", superAdminId);
        return "admin/add-admin";
    }
}
