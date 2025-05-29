package kdg.be.evalebike.service;

import kdg.be.evalebike.domain.Technician;
import kdg.be.evalebike.repository.BikeTestExecutionRepository;
import kdg.be.evalebike.repository.TechnicianRepository;
import kdg.be.evalebike.service.implementation.TechnicianServiceImpl;
import kdg.be.evalebike.service.implementation.ThymeleafService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@SpringBootTest
@ActiveProfiles("test")
public class TechnicianServiceUnitTest {
    private TechnicianServiceImpl sut;
    private TechnicianRepository technicianRepository;
    private BikeTestExecutionRepository bikeTestExecutionRepository;
    private ThymeleafService thymeleafService;


    @BeforeEach
    void setUp() {
        technicianRepository = mock(TechnicianRepository.class);
        sut = new TechnicianServiceImpl(technicianRepository, bikeTestExecutionRepository, thymeleafService);
    }

    @Test // passed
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
