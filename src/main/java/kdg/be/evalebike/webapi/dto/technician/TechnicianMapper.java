package kdg.be.evalebike.webapi.dto.technician;


import kdg.be.evalebike.domain.Admin;
import kdg.be.evalebike.domain.Technician;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;



@Mapper(componentModel = "spring")
public interface TechnicianMapper {

    @Mapping(target = "id", ignore = true) // ID is auto-generated
    @Mapping(target = "createdDate", expression = "java(java.time.LocalDate.now())") // Set creation date
    @Mapping(target = "password", source = "password", qualifiedByName = "encodePassword") // Hash password
    @Mapping(target = "admin", source = "adminId", qualifiedByName = "mapAdminId") // Convert adminId to Admin
    @Mapping(target = "customers", ignore = true) // Ignore customers mapping
    @Mapping(target = "technicianBenches", ignore = true) // Ignore technicianBenches mapping
    Technician toEntity(TechnicianAddedDTO dto);


    @Mapping(target = "adminId", source = "admin.id") // ✅ Now correctly maps Admin ID
    TechnicianResponseDTO toDto(Technician technician);

    @Named("encodePassword")
    default String encodePassword(String password) {
        return new BCryptPasswordEncoder().encode(password);
    }

    @Named("mapAdminId")
    default Admin mapAdminId(Integer adminId) {
        if (adminId == null) {
            return null;
        }
        Admin admin = new Admin();
        admin.setId(adminId);
        return admin;
    }
}
