package kdg.be.evalebike.webapi.dto.bench;

import kdg.be.evalebike.domain.Bench;
import org.mapstruct.Mapper;

import static org.mapstruct.MappingConstants.ComponentModel.SPRING;

@Mapper(componentModel = SPRING)
public interface BenchMapper {
    BenchDTO toBenchDto(Bench Bench);
}
