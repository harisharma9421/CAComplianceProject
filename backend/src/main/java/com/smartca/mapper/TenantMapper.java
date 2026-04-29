package com.smartca.mapper;

import com.smartca.dto.response.TenantResponse;
import com.smartca.entity.Tenant;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface TenantMapper {
    TenantResponse toResponse(Tenant tenant);
}
