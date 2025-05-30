package kdg.be.evalebike.webapi;

import kdg.be.evalebike.TestHelper;
import kdg.be.evalebike.domain.Technician;
import kdg.be.evalebike.domain.UserStatus;
import kdg.be.evalebike.repository.TechnicianRepository;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.security.test.context.support.TestExecutionEvent;
import org.springframework.security.test.context.support.WithUserDetails;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class TechnicianApiControllerTest {
    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private TestHelper testHelper;

    @Autowired
    private TechnicianRepository technicianRepository;

    @BeforeEach
    void tearDown() {
        testHelper.cleanUp();
        testHelper.createTechnician();
        testHelper.createSuperAdmin();
    }

    @Test
    @WithUserDetails(value = "admin@kdg.be", setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldRegisterTechnicianWithStatusApproved() throws Exception {
        final var request = post("/api/technicians")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .accept(MediaType.APPLICATION_JSON)
                .content(String.format("""
                {
                    "email": "%s",
                    "name": "%s",
                    "surname": "%s",
                    "password": "%s",
                    "phoneNumber": "%s"
                }
                """, "newtech@kdg.be", "Alice", "Smith", "password", "123456789"));

        mockMvc.perform(request)
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.email").value("newtech@kdg.be"))
                .andExpect(jsonPath("$.surname").value("Smith"));
        Technician savedTech = technicianRepository.findByEmail("newtech@kdg.be")
                .orElseThrow(() -> new AssertionError("Technician not found in DB"));
        assertNotNull(savedTech);
        assertThat(savedTech.getStatus()).isEqualTo(UserStatus.APPROVED);
    }

    @Test
    @WithUserDetails(value = "tech@kdg.be", setupBefore = TestExecutionEvent.TEST_EXECUTION)
    void shouldRegisterTechnicianWithStatusPending() throws Exception {
        final var request = post("/api/technicians")
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .accept(MediaType.APPLICATION_JSON)
                .content(String.format("""
                {
                    "email": "%s",
                    "name": "%s",
                    "surname": "%s",
                    "password": "%s",
                    "phoneNumber": "%s"
                }
                """, "pendingtech@kdg.be", "Bob", "Builder", "password", "987654321"));

        mockMvc.perform(request)
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.email").value("pendingtech@kdg.be"))
                .andExpect(jsonPath("$.surname").value("Builder"));
    }
}