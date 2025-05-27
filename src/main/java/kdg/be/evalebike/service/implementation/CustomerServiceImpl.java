package kdg.be.evalebike.service.implementation;

import jakarta.mail.MessagingException;
import kdg.be.evalebike.domain.*;
import kdg.be.evalebike.exception.NotFoundException;
import kdg.be.evalebike.repository.*;
import kdg.be.evalebike.security.CustomUserDetails;
import kdg.be.evalebike.service.CustomerService;
import kdg.be.evalebike.service.TestExecutionService;
import kdg.be.evalebike.service.UserAccountService;
import kdg.be.evalebike.service.implementation.util.PdfUtil;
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
    private final Logger logger = LoggerFactory.getLogger(CustomerServiceImpl.class);
    private final TechnicianRepository technicianRepository;
    private final CustomerTechnicianRepository customerTechnicianRepository;
    private final TestExecutionService testExecutionService;
    private final ThymeleafService thymeleafService;
    private final MailService mailService;


    public CustomerServiceImpl(CustomerRepository customerRepository, BikeRepository bikeRepository, BikeTestExecutionRepository testExecutionRepository, TestResultRepository testResultRepository, UserAccountService userAccountService, TechnicianRepository technicianRepository, CustomerTechnicianRepository customerTechnicianRepository, TestExecutionService testExecutionService, ThymeleafService thymeleafService, MailService mailService) {
        this.customerRepository = customerRepository;
        this.bikeRepository = bikeRepository;
        this.testExecutionRepository = testExecutionRepository;
        this.testResultRepository = testResultRepository;
        this.userAccountService = userAccountService;
        this.technicianRepository = technicianRepository;
        this.customerTechnicianRepository = customerTechnicianRepository;
        this.testExecutionService = testExecutionService;
        this.thymeleafService = thymeleafService;
        this.mailService = mailService;
    }

    @Override
    public void remove(Integer customerId) {
        final Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> NotFoundException.forCustomer(customerId));

        customer.setCustomerTechnicians(null);
        customerRepository.save(customer);

        List<Bike> bikes = customer.getBikes();
        if (bikes != null) {
            bikeRepository.deleteByCustomerId(customerId);
        }
        customerRepository.delete(customer);
    }

    @Override
    public Customer save(Customer customer, CustomUserDetails customUserDetails) {
        logger.info("Create new customer");
        customer.setStatus(UserStatus.APPROVED);
        try {
            if (customer.getName() == null || customer.getName().isEmpty()) {
                logger.error("Customer name is invalid: {}", customer.getName());
                throw NotFoundException.forCustomer(customer.getId());
            }

            String role = customUserDetails.getUser().getRole();
            Technician technician;
            if ("TECHNICIAN".equalsIgnoreCase(role)) {
                technician = technicianRepository.findById(customUserDetails.getUser().getId())
                        .orElseThrow(() -> new NotFoundException("Technician not found with user ID: " + customUserDetails.getUser().getId()));
            }
            else {
                technician = technicianRepository.findById(customer.getId())
                        .orElseThrow(() -> new NotFoundException("Technician not found with user ID: " + customUserDetails.getUser().getId()));
            }
            CustomerTechnician link = new CustomerTechnician();
            link.setCustomer(customer);
            link.setTechnician(technician);
            customerRepository.save(customer);
            customerTechnicianRepository.save(link);
            userAccountService.sendPasswordSetupEmail(customer);
            return customer;
        } catch (RuntimeException e) {
            logger.error(e.getMessage());
            throw e;
        }
    }

    @Override
    public Customer getByID(Integer id) {
        return customerRepository.findById(id).orElseThrow(() -> NotFoundException.forCustomer(id));
    }

    @Override
    public List<Customer> getAllCustomers() {
        return customerRepository.findAll();
    }

    @Override
    public Customer getCustomerByEmail(String email) {
        return customerRepository.findByEmail(email).orElseThrow();
    }

    @Override
    public List<Customer> filterCustomers(Integer id, String name, String surname, String email, Integer technicianId) {
        logger.info("Filtering customers by - Name: {}, Surname: {}, Technician ID: {}", name, surname, technicianId);

        if ((name == null || name.isEmpty()) &&
                (surname == null || surname.isEmpty()) &&
                (email == null || email.isEmpty()) &&
                (technicianId == null || technicianId <= 0)) {
            logger.info("No filters applied, returning all customers");
            return customerRepository.findAll();
        }

        List<Customer> customers = customerRepository.findAll();

        if (name != null && !name.isEmpty()) {
            customers = customers.stream()
                    .filter(c -> name.equalsIgnoreCase(c.getName()))
                    .collect(Collectors.toList());
        }
        if (surname != null && !surname.isEmpty()) {
            customers = customers.stream()
                    .filter(c -> surname.equalsIgnoreCase(c.getSurname()))
                    .collect(Collectors.toList());
        }
        if (email != null && !email.isEmpty()) {
            customers = customers.stream()
                    .filter(c -> email.equalsIgnoreCase(c.getEmail()))
                    .collect(Collectors.toList());
        }
        if (technicianId != null && technicianId > 0) {
            customers = customers.stream()
                    .filter(c -> c.getCustomerTechnicians() != null &&
                            c.getCustomerTechnicians().stream()
                                    .map(CustomerTechnician::getTechnician)
                                    .anyMatch(t -> t.getId().equals(technicianId)))
                    .collect(Collectors.toList());
        }
        return customers;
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
                .orElseThrow(() -> new NotFoundException("Customer not found"));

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
        return customerRepository.save(customer);
    }


    @Override
    public byte[] exportTestToPdf(Integer testExecutionId) {
        BikeTestExecution execution = testExecutionRepository.findByIdWithDetails(testExecutionId);
        if (execution == null) {
            throw new IllegalArgumentException("Test execution not found");
        }
        Map<String, Object> model = testExecutionService.getCustomerTestDetails(execution);
        String html = thymeleafService.process("customer/pdf-test-details", model);
        return PdfUtil.getBytes(html);
    }

    @Override
    public void sendTestPdfByEmail(Integer testExecutionId, String username) {
        BikeTestExecution execution = testExecutionService.findByIdWithDetails(testExecutionId);

        byte[] pdfBytes = exportTestToPdf(testExecutionId);

        String email = execution.getBike().getCustomer().getEmail();
        String subject = "Your Bike Test Details";
        String text = "Dear customer,\n\nPlease find attached your bike test details as a PDF.\n\nBest regards,\nYour Team";

        try {
            mailService.sendPdf(email, subject, text, pdfBytes, "test-details.pdf");
        } catch (MessagingException e) {
            throw new RuntimeException("Failed to send email", e);
        }
    }
}