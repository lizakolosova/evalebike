package kdg.be.evalebike.service;

import kdg.be.evalebike.domain.Bike;
import kdg.be.evalebike.domain.Customer;
import kdg.be.evalebike.domain.Technician;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

public interface TechnicianService {
    Technician addTechnician(Technician technician);
    List<Technician> getAllTechnicians();
    Technician patch(final Integer technicianId, final String email, final String name, final String surname, final String phoneNumber);
    void remove(int technicianId);
}
