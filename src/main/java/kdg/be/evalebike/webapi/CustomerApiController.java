package kdg.be.evalebike.webapi;


import jakarta.validation.Valid;
import kdg.be.evalebike.domain.Customer;
import kdg.be.evalebike.service.CustomerService;
import kdg.be.evalebike.webapi.dto.bike.BikeResponseDTO;
import kdg.be.evalebike.webapi.dto.customer.CustomerAddedDTO;
import kdg.be.evalebike.webapi.dto.customer.CustomerBikeDTO;
import kdg.be.evalebike.webapi.dto.customer.CustomerMapper;
import kdg.be.evalebike.webapi.dto.customer.CustomerResponseDTO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/customers")
public class CustomerApiController {

    private final CustomerService customerService;
    private final CustomerMapper customerMapper;

    private static final Logger logger = LoggerFactory.getLogger(CustomerApiController.class);

    public CustomerApiController(CustomerService customerService, CustomerMapper customerMapper) {
        this.customerService = customerService;
        this.customerMapper = customerMapper;
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCustomer(@PathVariable("id") final int customerId) {
        logger.info("Deleting customer with id {}", customerId);
        customerService.remove(customerId);
        return ResponseEntity.noContent().build();
    }

    @PostMapping
    public ResponseEntity<CustomerResponseDTO> addCustomer(@Valid @RequestBody CustomerAddedDTO customerDTO) {
        logger.info("Adding customer {}", customerDTO);
        Customer customer = customerMapper.toEntity(customerDTO);
        Customer savedCustomer = customerService.save(customer);
        CustomerResponseDTO responseDTO = customerMapper.toDto(savedCustomer);
        return ResponseEntity.status(HttpStatus.CREATED).body(responseDTO);
    }

    @PostMapping
    public ResponseEntity<CustomerBikeDTO> addCustomerBike(@Valid @RequestBody CustomerAddedDTO customer, @RequestBody BikeResponseDTO bike){



        return null;
    }

//    //RESTFUL conventions say that you DON'T put action in the mapping
//    // "addCutomerBike" is not good practice and I would put there just /api/customers
//    @PostMapping("/addCustomerBike")
//    public ResponseEntity<CustomerBikeDTO> addCustomer(@RequestBody /* @Valid - you put it to make dto validation work*/ CustomerBikeDTO customerBikeDTO /*, BindingResult bindingResult - you put that to bind validation with this controller so if the person put something wrong it would give bad request*/) {
////        if (bindingResult.hasErrors()) {
////            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid data");
////        }
//// I removed this try-catch because for post we only need to do return created and bad request
//            customerService.saveCustomerAndBike(customerBikeDTO);
//            return new ResponseEntity<>(customerBikeDTO, HttpStatus.CREATED);//return ResponseEntity.ok("Customer and bike details saved successfully"); //.ok oor new ResponseEntityi<>(customerbikedto, httpstatus.created)?
//    }
//
//    @GetMapping("/{id}")
//    public ResponseEntity<CustomerDto> getCustomerById(@PathVariable("id") int customerId) {
//        Optional<Customer> customer = customerService.getCustomerById(customerId);
//        //IT'S PERFECT GOOD JOB
//        if (customer.isPresent()) {
//            Customer c = customer.get();
//            List<BikeResponseDTO> bikes = c.getBikes().stream()
//                    .map(bike -> new BikeResponseDTO(bike.getId(), bike.getBrand(), bike.getMotorType(), bike.getDescription()))
//                    .collect(Collectors.toList());
//
//            CustomerDto customerResponseDTO = new CustomerDto(
//                    c.getId(),
//                    c.getName(),
//                    c.getSurname(),
//                    c.getEmail(),
//                    c.getPhoneNumber(),
//                    bikes
//            );
//            return ResponseEntity.ok(customerResponseDTO);
//        } else {
//            return ResponseEntity.notFound().build();
//        }
//    }
//
//    @DeleteMapping("/{id}")
//    public ResponseEntity<Void> deleteCustomer(@PathVariable("id") int customerId) {
//        // sooo you put okay here which may make sense, but think about it - when you delete you have nothing - that's why you need
//        // to return no content here and not found yeah you were right. Actually all these things are pretty logical for each verb.
//        // MAPPING IS GOOD, EXQUISITE.
//        if (customerService.deleteCustomerById(customerId)) {
//            return ResponseEntity.noContent().build();
//        } else {
//            return ResponseEntity.notFound().build();
//        }
//    }
//
//    @PutMapping("/{id}")
//    public ResponseEntity<String> updateCustomer(@PathVariable("id") int customerId,
//                                                 @RequestBody /* @Valid */ CustomerBikeDTO customerBikeDTO /*, BindingResult bindingResult*/) {
//        //again try-catch not needed here but the rest is good - for finding 1 record you need OK and not found
//        // I would actually put patchMapping here also because with put you need to update all the columns but with patch you
//        // can both update all of them and partially too
//        // For patch it will be almost the same as for post
////         if (bindingResult.hasErrors()) {
////         throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid data");
////         } else
//        if (customerService.updateCustomerAndBike(customerId, customerBikeDTO)) {
//            return ResponseEntity.noContent().build();
//        } else {
//            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Customer not found"); // I will not touch it I guess but I like ResponseEntity.notFound().build() more
//        }
//    }
//
//    //api/bikes instead?
//    //Answer: no if post nested you do it just like you did because you start from api like /api/customers/.. you don't need to repeat it one more time
//    @GetMapping("/{id}/bikes")
//    public ResponseEntity<List<BikeResponseDTO>> getBikesByCustomerId(@PathVariable("id") int customerId) {
//        Optional<Customer> customer = customerService.getCustomerById(customerId);
////Idk how to react to this one but I guess it's correct too very nice
//        if (customer.isPresent()) {
//            List<BikeResponseDTO> bikes = customer.get().getBikes().stream()
//                    .map(bike -> new BikeResponseDTO(bike.getId(), bike.getBrand(), bike.getMotorType(), bike.getDescription()))
//                    .collect(Collectors.toList());
//            return ResponseEntity.ok(bikes);
//        } else {
//            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ArrayList<>()); // I will not touch it too
//        }
}
