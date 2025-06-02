package kdg.be.evalebike.webapi.dto.bike;

import kdg.be.evalebike.domain.Bike;
import kdg.be.evalebike.domain.Customer;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;
@Mapper(componentModel = "spring")
public interface BikeMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "customer", source = "customerId", qualifiedByName = "mapCustomerId")
    @Mapping(target = "batteryCapacity", source = "batteryCapacity")
    @Mapping(target = "maxSupport", source = "maxSupport")
    @Mapping(target = "enginePowerMax", source = "enginePowerMax")
    @Mapping(target = "enginePowerNominal", source = "enginePowerNominal")
    @Mapping(target = "engineTorque", source = "engineTorque")
    @Mapping(target = "vibrMin", source = "vibrMin")
    @Mapping(target = "vibrMax", source = "vibrMax")
    @Mapping(target = "inspectionResults", source = "inspectionResults")
    Bike toEntity(BikeAddedDTO dto);

    @Mapping(target = "customerId", source = "customer.id")
    @Mapping(target = "batteryCapacity", source = "batteryCapacity")
    @Mapping(target = "maxSupport", source = "maxSupport")
    @Mapping(target = "enginePowerMax", source = "enginePowerMax")
    @Mapping(target = "enginePowerNominal", source = "enginePowerNominal")
    @Mapping(target = "engineTorque", source = "engineTorque")
    @Mapping(target = "vibrMin", source = "vibrMin")
    @Mapping(target = "vibrMax", source = "vibrMax")
    @Mapping(target = "inspectionResults", source = "inspectionResults")
    BikeResponseDTO toDto(Bike bike);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "customer", ignore = true)
    @Mapping(target = "inspectionResults", ignore = true)
    @Mapping(target = "checks", ignore = true)
    Bike toEntityForUpdate(BikeUpdateDTO bikeUpdateDTO);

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