package kdg.be.evalebike.service;

import kdg.be.evalebike.domain.Technician;
import kdg.be.evalebike.repository.BikeTestExecutionRepository;
import kdg.be.evalebike.repository.CustomerTechnicianRepository;
import kdg.be.evalebike.repository.LocationRepository;
import kdg.be.evalebike.repository.TechnicianRepository;
import kdg.be.evalebike.service.implementation.MailService;
import kdg.be.evalebike.service.implementation.TechnicianServiceImpl;
import kdg.be.evalebike.service.implementation.ThymeleafService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@ActiveProfiles("test")
public class TechnicianServiceUnitTest {
    @MockitoBean
    private TechnicianServiceImpl sut;
    private TechnicianRepository technicianRepository;
    private BikeTestExecutionRepository bikeTestExecutionRepository;
    private ThymeleafService thymeleafService;
    private  TestExecutionService testExecutionService;
    private MailService mailService;
    private LocationRepository locationRepository;
    private CustomerTechnicianRepository customerTechnicianRepository;

    @BeforeEach
    void setUp() {
        technicianRepository = mock(TechnicianRepository.class);
        sut = new TechnicianServiceImpl(technicianRepository, bikeTestExecutionRepository, thymeleafService,testExecutionService, mailService, customerTechnicianRepository, locationRepository);
    }

    @Test
    void getAllTechnicians() {
        // arrange
        final List<Technician> technicians = List.of();
        when(technicianRepository.findAll()).thenReturn((technicians));

        // act
        final List<Technician> actual = sut.getAllTechnicians();

        // assert
        assertEquals(technicians, actual);

    }

    @Test
    void shouldPatchTechnician() {
        // arrange
        final Technician technician = new Technician();
        when(technicianRepository.findById(1)).thenReturn(Optional.of(technician));

        // act
        final Technician patchedTechnician = sut.patch(1,"new_email","new_name","new_surname","254435432");

        // assert
        assertEquals("new_email", patchedTechnician.getEmail());
        assertEquals("new_name", patchedTechnician.getName());
        assertEquals("new_surname", patchedTechnician.getSurname());
        assertEquals("254435432", patchedTechnician.getPhoneNumber());
        assertEquals(technician,patchedTechnician);

    }
}
