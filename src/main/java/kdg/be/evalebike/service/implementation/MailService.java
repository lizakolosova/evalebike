package kdg.be.evalebike.service.implementation;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import kdg.be.evalebike.domain.BikeTestExecution;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

import java.time.format.DateTimeFormatter;
import java.util.Map;

@Service
public class MailService {

    private final JavaMailSender mailSender;

    private final TemplateEngine templateEngine;

    public MailService(JavaMailSender mailSender, TemplateEngine templateEngine) {
        this.mailSender = mailSender;
        this.templateEngine = templateEngine;
    }

    public void sendPasswordSetupEmail(String to, String link) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(to);
        message.setSubject("Set your password");
        message.setText("Hello,\n\nClick the link below to set your password:\n" + link + "\n\nThis link expires in 24 hours.");
        mailSender.send(message);
    }

    public void sendTestResultEmail(String to, BikeTestExecution execution) {
        Context context = new Context();
        context.setVariable("bikeBrand", execution.getBike().getBrand());
        context.setVariable("bikeType", execution.getBike().getMotorType());
        context.setVariable("date", execution.getExecutedAt().format(DateTimeFormatter.ofPattern("dd MMM yyyy")));
        context.setVariable("rating", "A"); // or dynamic rating if you calculate it
        context.setVariable("testResults", Map.of(
                "Battery Capacity Test", true,
                "Brake Test", false,
                "Lighting Test", true,
                "Tire Quality Test", true,
                "Full Power Test", false
        ));

        String htmlContent = templateEngine.process("email-test-results", context);

        MimeMessage mimeMessage = mailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(mimeMessage, "utf-8");
        try {
            helper.setText(htmlContent, true); // true = isHtml
            helper.setTo(to);
            helper.setSubject("Your eVALeBike Test Report");
            helper.setFrom("noreply@evalebike.com");
            mailSender.send(mimeMessage);
        } catch (MessagingException e) {
            throw new RuntimeException("Failed to send email", e);
        }
    }
}

