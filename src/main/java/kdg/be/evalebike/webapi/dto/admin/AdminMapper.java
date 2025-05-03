package kdg.be.evalebike.webapi.dto.admin;

import kdg.be.evalebike.domain.Admin;
import org.mapstruct.Mapper;

import static org.mapstruct.MappingConstants.ComponentModel.SPRING;

@Mapper(componentModel = SPRING)
public interface AdminMapper {
    AdminPatchDTO toDto(Admin admin);
    AdminDTO toAdminDto(Admin admin);
}
