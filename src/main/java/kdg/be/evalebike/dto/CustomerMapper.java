package kdg.be.evalebike.dto;

import kdg.be.evalebike.domain.Customer;
import kdg.be.evalebike.dto.CustomerAddedDTO;
import kdg.be.evalebike.dto.CustomerResponseDTO;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;

@Mapper(componentModel = "spring")
public interface CustomerMapper {

    @Mapping(target = "id", ignore = true) // ID is auto-generated
    @Mapping(target = "createdDate", expression = "java(java.time.LocalDate.now())")
    Customer toEntity(CustomerAddedDTO dto);

    CustomerResponseDTO toDto(Customer customer);
}
