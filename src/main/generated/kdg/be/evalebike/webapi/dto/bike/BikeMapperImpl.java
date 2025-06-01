package kdg.be.evalebike.webapi.dto.bike;

import java.util.LinkedHashMap;
import java.util.Map;
import javax.annotation.processing.Generated;
import kdg.be.evalebike.domain.Bike;
import kdg.be.evalebike.domain.Customer;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2025-06-01T16:10:23+0300",
    comments = "version: 1.6.3, compiler: javac, environment: Java 21.0.5 (Eclipse Adoptium)"
)
@Component
public class BikeMapperImpl implements BikeMapper {

    @Override
    public Bike toEntity(BikeAddedDTO dto) {
        if ( dto == null ) {
            return null;
        }

        Bike bike = new Bike();

        bike.setCustomer( mapCustomerId( dto.customerId() ) );
        bike.setBatteryCapacity( dto.batteryCapacity() );
        bike.setMaxSupport( dto.maxSupport() );
        bike.setEnginePowerMax( dto.enginePowerMax() );
        bike.setEnginePowerNominal( dto.enginePowerNominal() );
        bike.setEngineTorque( dto.engineTorque() );
        bike.setVibrMin( dto.vibrMin() );
        bike.setVibrMax( dto.vibrMax() );
        Map<String, Integer> map = dto.inspectionResults();
        if ( map != null ) {
            bike.setInspectionResults( new LinkedHashMap<String, Integer>( map ) );
        }
        bike.setBrand( dto.brand() );
        bike.setMotorType( dto.motorType() );
        bike.setDescription( dto.description() );

        return bike;
    }

    @Override
    public BikeResponseDTO toDto(Bike bike) {
        if ( bike == null ) {
            return null;
        }

        Integer customerId = null;
        Double batteryCapacity = null;
        Double maxSupport = null;
        Double enginePowerMax = null;
        Double enginePowerNominal = null;
        Double engineTorque = null;
        Double vibrMin = null;
        Double vibrMax = null;
        Map<String, Integer> inspectionResults = null;
        Integer id = null;
        String brand = null;
        String motorType = null;
        String description = null;

        customerId = bikeCustomerId( bike );
        batteryCapacity = bike.getBatteryCapacity();
        maxSupport = bike.getMaxSupport();
        enginePowerMax = bike.getEnginePowerMax();
        enginePowerNominal = bike.getEnginePowerNominal();
        engineTorque = bike.getEngineTorque();
        vibrMin = bike.getVibrMin();
        vibrMax = bike.getVibrMax();
        Map<String, Integer> map = bike.getInspectionResults();
        if ( map != null ) {
            inspectionResults = new LinkedHashMap<String, Integer>( map );
        }
        id = bike.getId();
        brand = bike.getBrand();
        motorType = bike.getMotorType();
        description = bike.getDescription();

        BikeResponseDTO bikeResponseDTO = new BikeResponseDTO( id, brand, motorType, description, customerId, batteryCapacity, maxSupport, enginePowerMax, enginePowerNominal, engineTorque, vibrMin, vibrMax, inspectionResults );

        return bikeResponseDTO;
    }

    private Integer bikeCustomerId(Bike bike) {
        Customer customer = bike.getCustomer();
        if ( customer == null ) {
            return null;
        }
        return customer.getId();
    }
}
