package kdg.be.evalebike.service;

import kdg.be.evalebike.domain.Technician;

import java.util.List;

public interface TechnicianService {
    Technician addTechnician(Technician technician);
    List<Technician> getAllTechnicians();

}
