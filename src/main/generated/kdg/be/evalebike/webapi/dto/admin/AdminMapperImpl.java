package kdg.be.evalebike.webapi.dto.admin;

import javax.annotation.processing.Generated;
import kdg.be.evalebike.domain.Admin;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2025-06-01T16:10:23+0300",
    comments = "version: 1.6.3, compiler: javac, environment: Java 21.0.5 (Eclipse Adoptium)"
)
@Component
public class AdminMapperImpl implements AdminMapper {

    @Override
    public AdminDTO toAdminDto(Admin admin) {
        if ( admin == null ) {
            return null;
        }

        int id = 0;
        String name = null;
        String surname = null;
        String email = null;
        String phoneNumber = null;
        String password = null;

        if ( admin.getId() != null ) {
            id = admin.getId();
        }
        name = admin.getName();
        surname = admin.getSurname();
        email = admin.getEmail();
        phoneNumber = admin.getPhoneNumber();
        password = admin.getPassword();

        int super_admin_id = 0;

        AdminDTO adminDTO = new AdminDTO( id, name, surname, email, phoneNumber, password, super_admin_id );

        return adminDTO;
    }
}
