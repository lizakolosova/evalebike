package kdg.be.evalebike.controller;

import jakarta.servlet.http.HttpServletRequest;
import kdg.be.evalebike.domain.Bike;
import kdg.be.evalebike.domain.QRCode;
import kdg.be.evalebike.repository.QRCodeRepository;
import kdg.be.evalebike.security.CustomUserDetails;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Optional;

@Controller
@RequestMapping("/customerhistory")
public class CustomerTestHistory {

    private final QRCodeRepository qrCodeRepository;

    public CustomerTestHistory(QRCodeRepository codeRepository){
        qrCodeRepository=codeRepository;
    }

    @GetMapping("/{token}")
    public String viewCustomerTest(@PathVariable String token, Model model) {
        try {
            Optional<QRCode> historyOpt = qrCodeRepository.findByToken(token);
            if (historyOpt.isEmpty()) {
                model.addAttribute("error", "Test record not found");
                return "redirect:/";
            }

            QRCode qr = historyOpt.get();

            if (qr.getType() == QRCode.QRType.PRIVATE) {
                Authentication auth = SecurityContextHolder.getContext().getAuthentication();

                if (auth == null || !auth.isAuthenticated() || auth.getPrincipal().equals("anonymousUser")) {
                    return "redirect:/login?returnUrl=/customerhistory/" + token;
                }

                CustomUserDetails userDetails = getUserDetails(auth);
                if (userDetails == null) {
                    return "redirect:/login?returnUrl=/customerhistory/" + token;
                }

                Bike bike = qr.getBike();
                if (bike == null || bike.getCustomer() == null) {
                    model.addAttribute("error", "Access denied");
                    return "redirect:/";
                }

                String loggedInEmail = userDetails.getUsername();
                String customerEmail = bike.getCustomer().getEmail();

                if (!loggedInEmail.equalsIgnoreCase(customerEmail)) {
                    model.addAttribute("error", "Access denied");
                    return "redirect:/";
                }
            }

            model.addAttribute("bike", qr.getBike());
            model.addAttribute("isPublicView", qr.getType() == QRCode.QRType.PUBLIC);
            return "customer/customerhistory";

        } catch (Exception e) {
            model.addAttribute("error", "An error occurred while loading the test data");
            return "redirect:/";
        }
    }

    public static CustomUserDetails getUserDetails(Authentication auth) {
        if (auth != null && auth.getPrincipal() instanceof CustomUserDetails) {
            return (CustomUserDetails) auth.getPrincipal();
        }
        return null;
    }



}
