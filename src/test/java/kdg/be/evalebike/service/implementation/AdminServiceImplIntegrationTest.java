package kdg.be.evalebike.service.implementation;

import kdg.be.evalebike.TestHelper;
import kdg.be.evalebike.domain.Admin;
import kdg.be.evalebike.domain.UserStatus;
import kdg.be.evalebike.exception.NotFoundException;
import kdg.be.evalebike.repository.AdminRepository;
import kdg.be.evalebike.service.AdminService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
class AdminServiceImplIntegrationTest {

        @Autowired
        private AdminService sut;

        @Autowired
        private AdminRepository adminRepository;

        @Autowired
        private TestHelper testHelper;

        @BeforeEach
        void tearDown() {
            testHelper.cleanUp();
        }

        @Test
        void shouldAddAdmin() {
            // Arrange
            String name = "Alice";
            String surname = "Smith";
            String email = "alice@example.com";
            String phoneNumber = "1234567890";
            String rawPassword = "password123";
            UserStatus status = UserStatus.APPROVED;

            // Act
            Admin result = sut.add(name, surname, email, phoneNumber, rawPassword, status);

            // Assert
            assertNotNull(result);
            assertNotNull(result.getId());
            assertEquals(name, result.getName());
            assertEquals(surname, result.getSurname());
            assertEquals(email, result.getEmail());
            assertEquals(phoneNumber, result.getPhoneNumber());
            assertEquals(status, result.getStatus());
            assertEquals(LocalDate.now(), result.getCreatedDate());
        }
    @Test
    void shouldPatchAdmin() {
        // Arrange
        Admin admin = new Admin();
        admin.setName("John");
        admin.setSurname("Doe");
        admin.setEmail("john.doe@example.com");
        admin.setPhoneNumber("1112223333");
        admin.setPassword("encoded-password");
        admin.setStatus(UserStatus.APPROVED);
        admin.setCreatedDate(LocalDate.now());

        admin = adminRepository.save(admin);

        // Act
        Admin patchedAdmin = sut.patch(
                admin.getId(),
                "new.email@example.com",
                "Johnny",
                "Doer",
                "9998887777"
        );

        // Assert
        assertEquals("new.email@example.com", patchedAdmin.getEmail());
        assertEquals("Johnny", patchedAdmin.getName());
        assertEquals("Doer", patchedAdmin.getSurname());
        assertEquals("9998887777", patchedAdmin.getPhoneNumber());
    }

    @Test
    void shouldNotAddWhenAdminNotFound() {
        // Arrange
        int id = 99999;

        // Act
        Executable act = () -> sut.patch(
                id,
                "none@example.com",
                "No",
                "One",
                "88005553535"
        );

        // Assert
        assertThrows(NotFoundException.class, act);
    }
}