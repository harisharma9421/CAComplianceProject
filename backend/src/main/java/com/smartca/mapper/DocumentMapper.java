package com.smartca.mapper;

import com.smartca.dto.response.DocumentResponse;
import com.smartca.entity.Document;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface DocumentMapper {

    @Mapping(source = "tenant.id", target = "tenantId")
    @Mapping(source = "tenant.firmName", target = "tenantName")
    @Mapping(source = "clientUser.id", target = "clientUserId")
    @Mapping(source = "clientUser.fullName", target = "clientName")
    @Mapping(source = "service.id", target = "serviceId")
    @Mapping(source = "service.name", target = "serviceName")
    DocumentResponse toResponse(Document entity);
}
