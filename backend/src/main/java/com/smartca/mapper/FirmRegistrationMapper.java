package com.smartca.mapper;

import com.smartca.dto.response.FirmRegistrationResponse;
import com.smartca.entity.FirmRegistrationRequest;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface FirmRegistrationMapper {

    @Mapping(source = "createdTenant.id", target = "createdTenantId")
    FirmRegistrationResponse toResponse(FirmRegistrationRequest entity);
}
