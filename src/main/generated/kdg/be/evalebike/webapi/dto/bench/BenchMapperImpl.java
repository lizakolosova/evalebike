package kdg.be.evalebike.webapi.dto.bench;

import javax.annotation.processing.Generated;
import kdg.be.evalebike.domain.Bench;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2025-06-01T16:10:23+0300",
    comments = "version: 1.6.3, compiler: javac, environment: Java 21.0.5 (Eclipse Adoptium)"
)
@Component
public class BenchMapperImpl implements BenchMapper {

    @Override
    public BenchDTO toBenchDto(Bench Bench) {
        if ( Bench == null ) {
            return null;
        }

        Integer id = null;

        id = Bench.getId();

        boolean isActive = false;
        String locationCity = null;

        BenchDTO benchDTO = new BenchDTO( id, isActive, locationCity );

        return benchDTO;
    }
}
