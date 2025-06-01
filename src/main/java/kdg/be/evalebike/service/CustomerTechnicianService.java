package kdg.be.evalebike.service;

import kdg.be.evalebike.domain.CustomerTechnician;

public interface CustomerTechnicianService {
    CustomerTechnician save(int customerId, int technicianId);
}
