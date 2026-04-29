package com.smartca.mapper;

import com.smartca.dto.response.FirmServiceResponse;
import com.smartca.dto.response.ServiceResponse;
import com.smartca.entity.FirmServiceMapping;
import com.smartca.entity.ServiceMaster;
import com.smartca.enums.ServiceCategory;
import java.util.UUID;
import javax.annotation.processing.Generated;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-04-24T01:41:59+0530",
    comments = "version: 1.5.5.Final, compiler: javac, environment: Java 17.0.18 (Amazon.com Inc.)"
)
@Component
public class ServiceMapperImpl implements ServiceMapper {

    @Override
    public ServiceResponse toResponse(ServiceMaster entity) {
        if ( entity == null ) {
            return null;
        }

        ServiceResponse.ServiceResponseBuilder serviceResponse = ServiceResponse.builder();

        serviceResponse.id( entity.getId() );
        serviceResponse.code( entity.getCode() );
        serviceResponse.name( entity.getName() );
        serviceResponse.description( entity.getDescription() );
        serviceResponse.category( entity.getCategory() );
        serviceResponse.active( entity.getActive() );

        return serviceResponse.build();
    }

    @Override
    public FirmServiceResponse toFirmServiceResponse(FirmServiceMapping entity) {
        if ( entity == null ) {
            return null;
        }

        FirmServiceResponse.FirmServiceResponseBuilder firmServiceResponse = FirmServiceResponse.builder();

        firmServiceResponse.mappingId( entity.getId() );
        firmServiceResponse.serviceId( entityServiceId( entity ) );
        firmServiceResponse.code( entityServiceCode( entity ) );
        firmServiceResponse.name( entityServiceName( entity ) );
        firmServiceResponse.description( entityServiceDescription( entity ) );
        firmServiceResponse.category( entityServiceCategory( entity ) );
        firmServiceResponse.basePrice( entity.getBasePrice() );
        firmServiceResponse.customNotes( entity.getCustomNotes() );
        firmServiceResponse.offered( entity.getOffered() );

        return firmServiceResponse.build();
    }

    private UUID entityServiceId(FirmServiceMapping firmServiceMapping) {
        if ( firmServiceMapping == null ) {
            return null;
        }
        ServiceMaster service = firmServiceMapping.getService();
        if ( service == null ) {
            return null;
        }
        UUID id = service.getId();
        if ( id == null ) {
            return null;
        }
        return id;
    }

    private String entityServiceCode(FirmServiceMapping firmServiceMapping) {
        if ( firmServiceMapping == null ) {
            return null;
        }
        ServiceMaster service = firmServiceMapping.getService();
        if ( service == null ) {
            return null;
        }
        String code = service.getCode();
        if ( code == null ) {
            return null;
        }
        return code;
    }

    private String entityServiceName(FirmServiceMapping firmServiceMapping) {
        if ( firmServiceMapping == null ) {
            return null;
        }
        ServiceMaster service = firmServiceMapping.getService();
        if ( service == null ) {
            return null;
        }
        String name = service.getName();
        if ( name == null ) {
            return null;
        }
        return name;
    }

    private String entityServiceDescription(FirmServiceMapping firmServiceMapping) {
        if ( firmServiceMapping == null ) {
            return null;
        }
        ServiceMaster service = firmServiceMapping.getService();
        if ( service == null ) {
            return null;
        }
        String description = service.getDescription();
        if ( description == null ) {
            return null;
        }
        return description;
    }

    private ServiceCategory entityServiceCategory(FirmServiceMapping firmServiceMapping) {
        if ( firmServiceMapping == null ) {
            return null;
        }
        ServiceMaster service = firmServiceMapping.getService();
        if ( service == null ) {
            return null;
        }
        ServiceCategory category = service.getCategory();
        if ( category == null ) {
            return null;
        }
        return category;
    }
}
