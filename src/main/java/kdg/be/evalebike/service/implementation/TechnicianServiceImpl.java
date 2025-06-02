package kdg.be.evalebike.service.implementation;

import jakarta.mail.MessagingException;
import jakarta.transaction.Transactional;
import kdg.be.evalebike.domain.BikeTestExecution;
import kdg.be.evalebike.domain.BikeTestResult;
import kdg.be.evalebike.domain.Location;
import kdg.be.evalebike.domain.Technician;
import kdg.be.evalebike.exception.NotFoundException;
import kdg.be.evalebike.repository.BikeTestExecutionRepository;
import kdg.be.evalebike.repository.CustomerTechnicianRepository;
import kdg.be.evalebike.repository.LocationRepository;
import kdg.be.evalebike.repository.TechnicianRepository;
import kdg.be.evalebike.service.LocationService;
import kdg.be.evalebike.service.TechnicianService;
import kdg.be.evalebike.service.TestExecutionService;
import kdg.be.evalebike.service.implementation.util.PdfUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import java.io.Serializable;
import java.util.*;
import java.util.stream.Collectors;


@Service
@Transactional
public class TechnicianServiceImpl implements TechnicianService {

    private final TechnicianRepository technicianRepository;
    private final BikeTestExecutionRepository testExecutionRepository;
    private final ThymeleafService thymeleafService;
    private final TestExecutionService testExecutionService;
    private final MailService mailService;
    private final CustomerTechnicianRepository customerTechnicianRepository;

    private final Logger logger = LoggerFactory.getLogger(TechnicianServiceImpl.class);
    private final LocationRepository locationRepository;

    public TechnicianServiceImpl(TechnicianRepository technicianRepository, BikeTestExecutionRepository testExecutionRepository, ThymeleafService thymeleafService, TestExecutionService testExecutionService, MailService mailService, CustomerTechnicianRepository customerTechnicianRepository, LocationRepository locationRepository) {
        this.technicianRepository = technicianRepository;
        this.testExecutionRepository = testExecutionRepository;
        this.thymeleafService = thymeleafService;
        this.testExecutionService = testExecutionService;
        this.mailService = mailService;
        this.customerTechnicianRepository = customerTechnicianRepository;
        this.locationRepository = locationRepository;
    }

    @Override
    public Technician addTechnician(Technician technician, Integer locationId) {
        logger.info("add Technician");
        try {
            if (technician.getEmail() == null || technician.getEmail().isEmpty()) {
                logger.info("technician email is empty");
                throw new RuntimeException("Email is empty");
            }
            Location location = locationRepository.findById(locationId).orElseThrow(() -> new NotFoundException("location not found"));
            technician.setLocation(location);
            return technicianRepository.save(technician);

        } catch (RuntimeException e) {
            logger.error("add Technician failed", e);
            throw e;
        }
    }

    @Override
    public Technician getTechnician(int technicianId) {
        return technicianRepository.findById(technicianId)
                .orElseThrow(() -> new RuntimeException("Technician not found!"));
    }

    @Override
    public Technician patch(final Integer technicianId, final String email, final String name, final String surname, final String phoneNumber){
        final Technician technician = technicianRepository.findById(technicianId).orElseThrow();
        if (email != null && !email.isEmpty()) {
            technician.setEmail(email);
        }
        if (name != null && !name.isEmpty()) {
            technician.setName(name);
        }
        if (surname != null && !surname.isEmpty()) {
            technician.setSurname(surname);
        }
        if (phoneNumber != null && !phoneNumber.isEmpty()) {
            technician.setPhoneNumber(phoneNumber);
        }
        return technician;
    }

    @Override
    public void remove(int id) {
        customerTechnicianRepository.deleteByTechnicianId(id);
        technicianRepository.deleteById(id);
    }

    /**
     * Generates a PDF report for a bike test execution.
     * <p>
     * The report includes:
     * <ul>
     *     <li>Customer and bike details</li>
     *     <li>Grouped test results by criteria</li>
     *     <li>Average, min, max per criteria</li>
     *     <li>Data points with timestamps</li>
     * </ul>
     * Uses Thymeleaf to render the HTML and converts it into a PDF.
     *
     * @param testExecutionId the ID of the {@link BikeTestExecution} to export
     * @return a byte array of the generated PDF file
     * @throws IllegalArgumentException if the test execution is not found
     **/
    @Override
    public byte[] exportTestToPdf(Integer testExecutionId) {
        BikeTestExecution execution = testExecutionRepository.findByIdWithDetails(testExecutionId);

        if (execution == null) {
            throw new IllegalArgumentException("Test execution not found");
        }

        Map<String, Object> model = new HashMap<>();

        model.put("testId", testExecutionId);
        model.put("customer", Map.of(
                "name", execution.getBike().getCustomer().getName() + " " +
                        execution.getBike().getCustomer().getSurname(),
                "phoneNumber", execution.getBike().getCustomer().getPhoneNumber()
        ));
        model.put("bike", Map.of(
                "brand", execution.getBike().getBrand(),
                "motorType", execution.getBike().getMotorType(),
                "description", execution.getBike().getDescription()
        ));

        List<Map<String, Object>> resultsByCriteria = new ArrayList<>();
        Map<String, List<BikeTestResult>> groupedResults = execution.getTestResults()
                .stream()
                .collect(Collectors.groupingBy(
                        result -> result.getBikeTestCriteria().getCriteria()
                ));

        for (Map.Entry<String, List<BikeTestResult>> entry : groupedResults.entrySet()) {
            String criteriaName = entry.getKey();
            List<BikeTestResult> results = entry.getValue();

            results.sort(Comparator.comparing(BikeTestResult::getTimestamp));

            List<Double> numericValues = results.stream()
                    .map(BikeTestResult::getValue)
                    .toList();

            double average = numericValues.stream().mapToDouble(Double::doubleValue).average().orElse(0.0);
            double min = numericValues.stream().mapToDouble(Double::doubleValue).min().orElse(0.0);
            double max = numericValues.stream().mapToDouble(Double::doubleValue).max().orElse(0.0);

            List<Map<String, ? extends Serializable>> dataPoints = results.stream()
                    .map(result -> Map.of(
                            "value", result.getValue(),
                            "timestamp", (Serializable) result.getTimestamp()
                    ))
                    .collect(Collectors.toList());

            Map<String, Object> criteriaData = Map.of(
                    "criteriaName", criteriaName,
                    "average", average,
                    "minimum", min,
                    "maximum", max,
                    "dataPointsCount", results.size(),
                    "dataPoints", dataPoints
            );

            resultsByCriteria.add(criteriaData);
        }

        model.put("resultsByCriteria", resultsByCriteria);

        String html = thymeleafService.process("test/pdf-completed-test", model);

        return PdfUtil.getBytes(html);
    }

    @Override
    public void sendTestPdfByEmail(Integer testExecutionId) {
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

    @Override
    public List<Technician> getAllTechnicians() {
        return technicianRepository.findAll();
    }
}

