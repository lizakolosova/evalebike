package kdg.be.evalebike.webapi.dto.technician;

import java.time.LocalDate;
import javax.annotation.processing.Generated;
import kdg.be.evalebike.domain.Technician;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2025-06-01T16:10:23+0300",
    comments = "version: 1.6.3, compiler: javac, environment: Java 21.0.5 (Eclipse Adoptium)"
)
@Component
public class TechnicianMapperImpl implements TechnicianMapper {

    @Override
    public Technician toEntity(TechnicianAddedDTO dto) {
        if ( dto == null ) {
            return null;
        }

        Technician technician = new Technician();

        technician.setPassword( encodePassword( dto.password() ) );
        technician.setEmail( dto.email() );
        technician.setName( dto.name() );
        technician.setSurname( dto.surname() );
        technician.setPhoneNumber( dto.phoneNumber() );

        technician.setCreatedDate( java.time.LocalDate.now() );

        return technician;
    }

    @Override
    public TechnicianResponseDTO toDto(Technician technician) {
        if ( technician == null ) {
            return null;
        }

        Integer id = null;
        String name = null;
        String surname = null;
        String email = null;
        String phoneNumber = null;
        LocalDate createdDate = null;

        id = technician.getId();
        name = technician.getName();
        surname = technician.getSurname();
        email = technician.getEmail();
        phoneNumber = technician.getPhoneNumber();
        createdDate = technician.getCreatedDate();

        Integer adminId = null;

        TechnicianResponseDTO technicianResponseDTO = new TechnicianResponseDTO( id, name, surname, email, phoneNumber, createdDate, adminId );

        return technicianResponseDTO;
    }
}
