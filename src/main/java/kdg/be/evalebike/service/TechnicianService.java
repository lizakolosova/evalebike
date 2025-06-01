package kdg.be.evalebike.service;

import kdg.be.evalebike.domain.Customer;
import kdg.be.evalebike.domain.Technician;
import kdg.be.evalebike.security.CustomUserDetails;

import java.util.List;

public interface TechnicianService {
    Technician addTechnician(Technician technician, Integer locationId);
    Technician getTechnician(int technicianId);
    List<Technician> getAllTechnicians();
    Technician patch(final Integer technicianId, final String email, final String name, final String surname, final String phoneNumber);
    void remove(int technicianId);
    byte[] exportTestToPdf(Integer testExecutionId);
    void sendTestPdfByEmail(Integer testExecutionId);
}
