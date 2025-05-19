package kdg.be.evalebike.webapi.dto.customer;

import kdg.be.evalebike.domain.Customer;
import kdg.be.evalebike.domain.Technician;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

@Mapper(componentModel = "spring")
public interface CustomerMapper {

    @Mapping(target = "name", source = "name")
    @Mapping(target = "surname", source = "surname")
    @Mapping(target = "email", source = "email")
    CustomerFilterDTO toFilterDTO(Customer customer);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "bikes", ignore = true)
    Customer toEntity(CustomerAddedDTO dto);

    CustomerResponseDTO toDto(Customer customer);

    @Named("encodePassword")
    default String encodePassword(String password) {
        return new BCryptPasswordEncoder().encode(password);
    }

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
