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
    @Mapping(target = "technicianId", source = "technician.id")
    CustomerFilterDTO toFilterDTO(Customer customer);

    @Mapping(target = "id", ignore = true) // ID is auto-generated
    @Mapping(target = "password", source = "password", qualifiedByName = "encodePassword") // Hash password
    @Mapping(target = "technician", source = "technicianId", qualifiedByName = "mapTechnicianId") // ✅ Convert technicianId to Technician
    @Mapping(target = "bikes", ignore = true) // Ignoring bikes mapping
    Customer toEntity(CustomerAddedDTO dto);

    @Mapping(target = "technicianId", source = "technician.id") // ✅ Convert Technician to technicianId for response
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
