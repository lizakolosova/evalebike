package kdg.be.evalebike.webapi.dto.location;

import javax.annotation.processing.Generated;
import kdg.be.evalebike.domain.Location;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2025-06-01T16:10:23+0300",
    comments = "version: 1.6.3, compiler: javac, environment: Java 21.0.5 (Eclipse Adoptium)"
)
@Component
public class LocationMapperImpl implements LocationMapper {

    @Override
    public LocationDTO toLocationDTO(Location location) {
        if ( location == null ) {
            return null;
        }

        int id = 0;
        String shopName = null;
        String address = null;
        String zipcode = null;
        String city = null;

        if ( location.getId() != null ) {
            id = location.getId();
        }
        shopName = location.getShopName();
        address = location.getAddress();
        zipcode = location.getZipcode();
        city = location.getCity();

        LocationDTO locationDTO = new LocationDTO( id, shopName, address, zipcode, city );

        return locationDTO;
    }
}
