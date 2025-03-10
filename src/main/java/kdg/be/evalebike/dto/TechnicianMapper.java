package kdg.be.evalebike.dto;


import kdg.be.evalebike.domain.Technician;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import static org.mapstruct.MappingConstants.ComponentModel.SPRING;

@Mapper(componentModel = SPRING)
public interface TechnicianMapper {
    TechnicianAddedDTO toTechnicianAddedDTO(Technician technician);
}
