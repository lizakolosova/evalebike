package kdg.be.evalebike.controller.api;

import kdg.be.evalebike.domain.Bike;
import kdg.be.evalebike.domain.Customer;
import kdg.be.evalebike.service.CustomerService;
import kdg.be.evalebike.service.DTO.CustomerBikeDTO;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/technicians")
public class TechnicianRestAPIController {

    private final CustomerService customerService;

    public TechnicianRestAPIController(CustomerService customerService) {
        this.customerService = customerService;
    }
    // We need to change the mapping here
    @GetMapping("/testpage")
    public ResponseEntity<?> getTestData() {
        List<Customer> customers = customerService.getAllCustomers();

        if (customers.isEmpty()) {
            return ResponseEntity.badRequest().body("No customers have bee nfoudn");
        }

        Customer customer = customers.getLast();
        Bike latestBike = customer.getBikes().getFirst();

        return ResponseEntity.ok(new CustomerBikeDTO(
                customer.getName(),
                customer.getSurname(),
                customer.getEmail(),
                customer.getPhoneNumber(),
                customer.getPassword(),
                latestBike.getBrand(),
                latestBike.getMotorType(),
                latestBike.getDescription()
        ));
    }
}
