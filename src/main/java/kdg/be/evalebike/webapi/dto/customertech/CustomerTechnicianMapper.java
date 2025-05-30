package kdg.be.evalebike.webapi.dto.customertech;

import kdg.be.evalebike.domain.Customer;
import kdg.be.evalebike.domain.CustomerTechnician;
import kdg.be.evalebike.webapi.dto.customer.CustomerAddedDTO;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface CustomerTechnicianMapper {
    CustomerTechnicianDTO toDto(CustomerTechnician customerTechnician);
    CustomerTechnician toEntity(CustomerTechnicianDTO dto);
}
