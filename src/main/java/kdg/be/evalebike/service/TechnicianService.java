package kdg.be.evalebike.service;

import kdg.be.evalebike.domain.Customer;
import kdg.be.evalebike.domain.Technician;

import java.util.List;

public interface TechnicianService {
    Technician addTechnician(Technician technician);
//    Technician addTechnician(String name, String surname, String email, String phoneNumber, String password, Integer adminId);
    List<Technician> getAllTechnicians();
    Technician patch(final Integer technicianId, final String email, final String name, final String surname, final String phoneNumber);
}
