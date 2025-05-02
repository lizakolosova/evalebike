package kdg.be.evalebike.webapi.dto.customer;

import kdg.be.evalebike.domain.Customer;
import kdg.be.evalebike.domain.Technician;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;

@Mapper(componentModel = "spring")
public interface CustomerMapper {

    @Mapping(target = "name", source = "name")
    @Mapping(target = "surname", source = "surname")
    @Mapping(target = "email", source = "email")
    @Mapping(target = "technicianId", source = "technician.id")
    CustomerFilterDTO toFilterDTO(Customer customer);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "technician", source = "technicianId", qualifiedByName = "mapTechnicianId")
    @Mapping(target = "bikes", ignore = true)
    Customer toEntity(CustomerAddedDTO dto);

    @Mapping(target = "technicianId", source = "technician.id")
    CustomerResponseDTO toDto(Customer customer);

    @Named("mapTechnicianId")
    default Technician mapTechnicianId(Integer technicianId) {
        if (technicianId == null) {
            return null;
        }
        Technician technician = new Technician();
        technician.setId(technicianId);
        return technician;
    }
}
