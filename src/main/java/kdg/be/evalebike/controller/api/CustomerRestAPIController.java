package kdg.be.evalebike.controller.api;


import kdg.be.evalebike.domain.Customer;
import kdg.be.evalebike.service.CustomerService;
import kdg.be.evalebike.service.DTO.BikeResponseDTO;
import kdg.be.evalebike.service.DTO.CustomerBikeDTO;
import kdg.be.evalebike.service.DTO.CustomerResponseDTO;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/customers")
public class CustomerRestAPIController {

    private final CustomerService customerService;

    public CustomerRestAPIController(CustomerService customerService) {
        this.customerService = customerService;
    }

    @PostMapping("/addCustomerBike")
    public ResponseEntity<CustomerBikeDTO> addCustomer(@RequestBody CustomerBikeDTO customerBikeDTO) {
        try {
            customerService.saveCustomerAndBike(customerBikeDTO);
            return new ResponseEntity<>(customerBikeDTO, HttpStatus.CREATED);//return ResponseEntity.ok("Customer and bike details saved successfully"); //.ok oor new ResponseEntityi<>(customerbikedto, httpstatus.created)?
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(CustomerBikeDTO.getNullDTO());//.body("Error saving customer and bike details");
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<CustomerResponseDTO> getCustomerById(@PathVariable("id") int customerId) {
        Optional<Customer> customer = customerService.getCustomerById(customerId);

        if (customer.isPresent()) {
            Customer c = customer.get();
            List<BikeResponseDTO> bikes = c.getBikes().stream()
                    .map(bike -> new BikeResponseDTO(bike.getId(), bike.getBrand(), bike.getMotorType(), bike.getDescription()))
                    .collect(Collectors.toList());

            CustomerResponseDTO customerResponseDTO = new CustomerResponseDTO(
                    c.getId(),
                    c.getName(),
                    c.getSurname(),
                    c.getEmail(),
                    c.getPhoneNumber(),
                    bikes
            );
            return ResponseEntity.ok(customerResponseDTO);
        } else {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(CustomerResponseDTO.nullDTO());
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteCustomer(@PathVariable("id") int customerId) {
        try {
            if (customerService.deleteCustomerById(customerId)) {
                return ResponseEntity.ok("Customer and bike details deleted successfully");
            } else {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Customer not found");
            }
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Error deleting customer and bike details");
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<String> updateCustomer(@PathVariable("id") int customerId,
                                                 @RequestBody CustomerBikeDTO customerBikeDTO) {
        try {
            if (customerService.updateCustomerAndBike(customerId, customerBikeDTO)) {
                return ResponseEntity.ok("Customer and bike details updated successfully");
            } else {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Customer not found");
            }
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Error updating customer and bike details");
        }
    }

    //api/bikes instead?
    @GetMapping("/{id}/bikes")
    public ResponseEntity<List<BikeResponseDTO>> getBikesByCustomerId(@PathVariable("id") int customerId) {
        Optional<Customer> customer = customerService.getCustomerById(customerId);

        if (customer.isPresent()) {
            List<BikeResponseDTO> bikes = customer.get().getBikes().stream()
                    .map(bike -> new BikeResponseDTO(bike.getId(), bike.getBrand(), bike.getMotorType(), bike.getDescription()))
                    .collect(Collectors.toList());
            return ResponseEntity.ok(bikes);
        } else {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ArrayList<>());
        }
    }


}
