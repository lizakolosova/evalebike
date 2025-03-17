package kdg.be.evalebike.webapi.dto;

import kdg.be.evalebike.domain.Admin;
import org.mapstruct.Mapper;

import static org.mapstruct.MappingConstants.ComponentModel.SPRING;

@Mapper(componentModel = SPRING)
public interface AdminMapper {
    AdminDto toAdminDto(Admin admin);
}
