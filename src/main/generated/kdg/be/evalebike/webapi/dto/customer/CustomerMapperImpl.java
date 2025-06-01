package kdg.be.evalebike.webapi.dto.customer;

import java.time.LocalDate;
import javax.annotation.processing.Generated;
import kdg.be.evalebike.domain.Customer;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2025-06-01T16:10:23+0300",
    comments = "version: 1.6.3, compiler: javac, environment: Java 21.0.5 (Eclipse Adoptium)"
)
@Component
public class CustomerMapperImpl implements CustomerMapper {

    @Override
    public CustomerFilterDTO toFilterDTO(Customer customer) {
        if ( customer == null ) {
            return null;
        }

        String name = null;
        String surname = null;
        String email = null;
        Integer id = null;

        name = customer.getName();
        surname = customer.getSurname();
        email = customer.getEmail();
        id = customer.getId();

        Integer technicianId = null;

        CustomerFilterDTO customerFilterDTO = new CustomerFilterDTO( id, name, surname, email, technicianId );

        return customerFilterDTO;
    }

    @Override
    public Customer toEntity(CustomerAddedDTO dto) {
        if ( dto == null ) {
            return null;
        }

        Customer customer = new Customer();

        customer.setEmail( dto.email() );
        customer.setName( dto.name() );
        customer.setSurname( dto.surname() );
        customer.setPhoneNumber( dto.phoneNumber() );

        return customer;
    }

    @Override
    public CustomerResponseDTO toDto(Customer customer) {
        if ( customer == null ) {
            return null;
        }

        Integer id = null;
        String name = null;
        String surname = null;
        String email = null;
        String phoneNumber = null;
        LocalDate createdDate = null;

        id = customer.getId();
        name = customer.getName();
        surname = customer.getSurname();
        email = customer.getEmail();
        phoneNumber = customer.getPhoneNumber();
        createdDate = customer.getCreatedDate();

        Integer technicianId = null;

        CustomerResponseDTO customerResponseDTO = new CustomerResponseDTO( id, name, surname, email, phoneNumber, createdDate, technicianId );

        return customerResponseDTO;
    }
}
