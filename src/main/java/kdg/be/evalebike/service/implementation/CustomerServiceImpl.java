package kdg.be.evalebike.service.implementation;

import kdg.be.evalebike.controller.viewmodel.BikeViewModel;
import kdg.be.evalebike.domain.Bike;
import kdg.be.evalebike.domain.BikeTestExecution;
import kdg.be.evalebike.domain.BikeTestResult;
import kdg.be.evalebike.domain.Customer;
import kdg.be.evalebike.repository.*;
import kdg.be.evalebike.service.CustomerService;
import kdg.be.evalebike.service.UserAccountService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

import java.util.List;
import java.util.stream.Collectors;


@Service
@Transactional
public class CustomerServiceImpl implements CustomerService {

    private final CustomerRepository customerRepository;
    private final BikeRepository bikeRepository;
    private final BikeTestExecutionRepository testExecutionRepository;
    private final TestResultRepository testResultRepository;
    private final UserAccountService userAccountService;
    private final Logger logger = LoggerFactory.getLogger(CustomerServiceImpl.class
    );

    public CustomerServiceImpl(CustomerRepository customerRepository, BikeRepository bikeRepository, BikeTestExecutionRepository testExecutionRepository, TestResultRepository testResultRepository, UserAccountService userAccountService) {
        this.customerRepository = customerRepository;
        this.bikeRepository = bikeRepository;
        this.testExecutionRepository = testExecutionRepository;
        this.testResultRepository = testResultRepository;
        this.userAccountService = userAccountService;
    }

    @Override
    public void remove(Integer customerId) {
        // Find customer or throw exception if not found
        final Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> new RuntimeException("Customer not found"));

        // Nullify the reference to the technician
        customer.setTechnician(null);
        customerRepository.save(customer);

        // Delete bikes associated with the customer manually (if cascade is not enabled)
        List<Bike> bikes = customer.getBikes();
        if (bikes != null) {
            bikeRepository.deleteByCustomerId(customerId);  // Delete all bikes associated with the customer
        }
        customerRepository.delete(customer);
    }

    @Override
    public Customer save(Customer customer) {
        logger.info("Create new customer");
        try {
            if (customer.getName() == null || customer.getName().isEmpty()) {
                logger.error("Customer name is invalid: {}", customer.getName());
                throw new RuntimeException();
            }
            customerRepository.save(customer);
            userAccountService.sendPasswordSetupEmail(customer);
            return customer;
        } catch (RuntimeException e) {
            logger.error(e.getMessage());
            throw e;
        }
    }

    @Override
    public Customer getByID(Integer id) {
        return customerRepository.findById(id).get();
    }

    @Override
    public List<Customer> getAllCustomers() {
        return customerRepository.findAll();
    }

    @Override
    public List<Customer> findAll() {
        return customerRepository.findAll();
    }

    @Override
    public Optional<Customer> getCustomerByEmail(String email) {
        return customerRepository.findByEmail(email);
    }

    @Override
    public Optional<Bike> getBikesForCustomer(Integer customerId) {
        return bikeRepository.findByCustomerId(customerId);
    }


    @Override
    public List<Customer> filterCustomers(Integer id, String name, String surname, String email, Integer technicianId) {
        logger.info("Filtering customers by - Name: {}, Surname: {}, Technician ID: {}", name, surname, technicianId);

        List<Customer> customers = new ArrayList<>();

        // Apply name filter if provided
        if (name != null && !name.isEmpty()) {
            logger.info("Filtering by name: {}", name);
            customers.addAll(customerRepository.filterCustomerByFirstName(name));
        }

        // Apply surname filter if provided
        if (surname != null && !surname.isEmpty()) {
            logger.info("Filtering by surname: {}", surname);
            customers.addAll(customerRepository.filterCustomerBySurname(surname));
        }

        // Apply email filter if provided
        if (email != null && !email.isEmpty()) {
            logger.info("Filtering by email: {}", email);
            customers.addAll(customerRepository.findByEmailCustomer(email));
        }

        // Apply technicianId filter if provided
        if (technicianId != null && technicianId > 0) {
            logger.info("Filtering by technicianId: {}", technicianId);
            customers.addAll(customerRepository.filterCustomerByTechnicianID(technicianId));
        }

        // Remove duplicates and return the final list
        if (customers.isEmpty()) {
            logger.info("No filters applied, returning all customers");
            return new ArrayList<>();  // Return empty list if no filters
        }

        // Remove duplicates (if any)
        return customers.stream().distinct().collect(Collectors.toList());
    }


    @Override
    public Map<String, Object> getTestResultForCustomer(Integer id) {
        Map<String, Object> response = new HashMap<>();

        BikeTestExecution testExecution = testExecutionRepository.findByIdWithBikeAndCustomer(id);
        if (testExecution == null) return null;

        List<BikeTestResult> testResults = testResultRepository.findByBikeTestExecutionFetch(testExecution);

        String testReport = String.format(
                "Test Type: %s\nExecution ID: %d\n",
                testExecution.getTestType().getTestName(),
                testExecution.getId()
        );

        List<Map<String, String>> resultData = new ArrayList<>();
        for (BikeTestResult result : testResults) {
            Map<String, String> resultMap = new HashMap<>();
            resultMap.put("column", result.getBikeTestCriteria().getCriteria());
            resultMap.put("value", String.valueOf(result.getValue()));
            resultData.add(resultMap);
        }

        Bike bike = testExecution.getBike();
        Customer customer = bike.getCustomer();

        response.put("testReport", testReport);
        response.put("resultData", resultData);
        response.put("customer", Map.of(
                "name", customer.getName() + " " + customer.getSurname(),
                "phoneNumber", customer.getPhoneNumber()
        ));
        response.put("bike", Map.of(
                "brand", bike.getBrand(),
                "motorType", bike.getMotorType(),
                "description", bike.getDescription()
        ));

        return response;
    }

    @Override
    public List<Map<String, Object>> getTestHistoryForCustomer(String username) {
        Customer customer = customerRepository.findByEmail(username)
                .orElseThrow(() -> new RuntimeException("Customer not found"));

        List<Map<String, Object>> history = new ArrayList<>();
        List<Bike> bikes = customer.getBikes();

        for (Bike bike : bikes) {
            for (BikeTestExecution execution : testExecutionRepository.findByBikeIdWithTestType(bike.getId())) {
                Map<String, Object> entry = new HashMap<>();
                entry.put("testExecutionId", execution.getId());
                entry.put("testType", execution.getTestType().getTestName());
                entry.put("bikeBrand", bike.getBrand());
                entry.put("bikeId", bike.getId());
                entry.put("bikeType",bike.getMotorType());
                entry.put("date",execution.getExecutedAt());
                history.add(entry);
            }
        }

        return history;
    }

    @Override
    public Customer patch(Integer customerId, String email, String name, String surname, String phoneNumber) {
        final Customer customer = getByID(customerId);
        if (email != null && !email.isEmpty()) {
            customer.setEmail(email);
        }
        if (name != null && !name.isEmpty()) {
            customer.setName(name);
        }
        if (surname != null && !surname.isEmpty()) {
            customer.setSurname(surname);
        }
        if (phoneNumber != null && !phoneNumber.isEmpty()) {
            customer.setPhoneNumber(phoneNumber);
        }
        return customer;
    }

}