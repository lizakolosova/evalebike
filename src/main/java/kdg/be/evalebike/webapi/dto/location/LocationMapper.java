package kdg.be.evalebike.webapi.dto.location;

import kdg.be.evalebike.domain.Location;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface LocationMapper {
    LocationDTO toLocationDTO(Location location);
}
