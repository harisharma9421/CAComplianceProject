package com.smartca.mapper;

import com.smartca.dto.response.FilingResponse;
import com.smartca.entity.Filing;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface FilingMapper {

    @Mapping(source = "tenant.id", target = "tenantId")
    @Mapping(source = "clientUser.id", target = "clientUserId")
    @Mapping(source = "clientUser.fullName", target = "clientName")
    @Mapping(source = "service.id", target = "serviceId")
    @Mapping(source = "service.name", target = "serviceName")
    FilingResponse toResponse(Filing entity);
}
