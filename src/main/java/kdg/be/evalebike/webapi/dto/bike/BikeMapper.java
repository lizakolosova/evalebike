package kdg.be.evalebike.webapi.dto.bike;

import kdg.be.evalebike.domain.Bike;
import kdg.be.evalebike.domain.Customer;
import kdg.be.evalebike.domain.Bench;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;

@Mapper(componentModel = "spring")
public interface BikeMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "customer", source = "customerId", qualifiedByName = "mapCustomerId")
    @Mapping(target = "bench", ignore = true)
    Bike toEntity(BikeAddedDTO dto);

    @Mapping(target = "customerId", source = "customer.id")
    //@Mapping(target = "bench", ignore = true) // Set bench to null
    BikeResponseDTO toDto(Bike bike);

    @Named("mapCustomerId")
    default Customer mapCustomerId(Integer customerId) {
        if (customerId == null) {
            return null;
        }
        Customer customer = new Customer();
        customer.setId(customerId);
        return customer;
    }
}
