package kdg.be.evalebike.webapi.dto.customertech;

import javax.annotation.processing.Generated;
import kdg.be.evalebike.domain.CustomerTechnician;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2025-06-01T16:10:23+0300",
    comments = "version: 1.6.3, compiler: javac, environment: Java 21.0.5 (Eclipse Adoptium)"
)
@Component
public class CustomerTechnicianMapperImpl implements CustomerTechnicianMapper {

    @Override
    public CustomerTechnicianDTO toDto(CustomerTechnician customerTechnician) {
        if ( customerTechnician == null ) {
            return null;
        }

        int id = 0;

        if ( customerTechnician.getId() != null ) {
            id = customerTechnician.getId();
        }

        int customerId = 0;
        int technicianId = 0;

        CustomerTechnicianDTO customerTechnicianDTO = new CustomerTechnicianDTO( id, customerId, technicianId );

        return customerTechnicianDTO;
    }

    @Override
    public CustomerTechnician toEntity(CustomerTechnicianDTO dto) {
        if ( dto == null ) {
            return null;
        }

        CustomerTechnician customerTechnician = new CustomerTechnician();

        customerTechnician.setId( dto.id() );

        return customerTechnician;
    }
}
