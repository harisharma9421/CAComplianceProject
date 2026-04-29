package com.smartca.mapper;

import com.smartca.dto.response.FirmServiceResponse;
import com.smartca.dto.response.ServiceResponse;
import com.smartca.entity.FirmServiceMapping;
import com.smartca.entity.ServiceMaster;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface ServiceMapper {

    ServiceResponse toResponse(ServiceMaster entity);

    @Mapping(source = "id", target = "mappingId")
    @Mapping(source = "service.id", target = "serviceId")
    @Mapping(source = "service.code", target = "code")
    @Mapping(source = "service.name", target = "name")
    @Mapping(source = "service.description", target = "description")
    @Mapping(source = "service.category", target = "category")
    FirmServiceResponse toFirmServiceResponse(FirmServiceMapping entity);
}
