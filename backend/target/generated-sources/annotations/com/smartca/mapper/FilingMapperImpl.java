package com.smartca.mapper;

import com.smartca.dto.response.FilingResponse;
import com.smartca.entity.Filing;
import com.smartca.entity.ServiceMaster;
import com.smartca.entity.Tenant;
import com.smartca.entity.User;
import java.util.UUID;
import javax.annotation.processing.Generated;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-04-24T01:41:58+0530",
    comments = "version: 1.5.5.Final, compiler: javac, environment: Java 17.0.18 (Amazon.com Inc.)"
)
@Component
public class FilingMapperImpl implements FilingMapper {

    @Override
    public FilingResponse toResponse(Filing entity) {
        if ( entity == null ) {
            return null;
        }

        FilingResponse.FilingResponseBuilder filingResponse = FilingResponse.builder();

        filingResponse.tenantId( entityTenantId( entity ) );
        filingResponse.clientUserId( entityClientUserId( entity ) );
        filingResponse.clientName( entityClientUserFullName( entity ) );
        filingResponse.serviceId( entityServiceId( entity ) );
        filingResponse.serviceName( entityServiceName( entity ) );
        filingResponse.id( entity.getId() );
        filingResponse.filingType( entity.getFilingType() );
        filingResponse.period( entity.getPeriod() );
        filingResponse.financialYear( entity.getFinancialYear() );
        filingResponse.referenceNumber( entity.getReferenceNumber() );
        filingResponse.acknowledgementNumber( entity.getAcknowledgementNumber() );
        filingResponse.status( entity.getStatus() );
        filingResponse.dueDate( entity.getDueDate() );
        filingResponse.submittedAt( entity.getSubmittedAt() );
        filingResponse.remarks( entity.getRemarks() );
        filingResponse.createdAt( entity.getCreatedAt() );

        return filingResponse.build();
    }

    private UUID entityTenantId(Filing filing) {
        if ( filing == null ) {
            return null;
        }
        Tenant tenant = filing.getTenant();
        if ( tenant == null ) {
            return null;
        }
        UUID id = tenant.getId();
        if ( id == null ) {
            return null;
        }
        return id;
    }

    private UUID entityClientUserId(Filing filing) {
        if ( filing == null ) {
            return null;
        }
        User clientUser = filing.getClientUser();
        if ( clientUser == null ) {
            return null;
        }
        UUID id = clientUser.getId();
        if ( id == null ) {
            return null;
        }
        return id;
    }

    private String entityClientUserFullName(Filing filing) {
        if ( filing == null ) {
            return null;
        }
        User clientUser = filing.getClientUser();
        if ( clientUser == null ) {
            return null;
        }
        String fullName = clientUser.getFullName();
        if ( fullName == null ) {
            return null;
        }
        return fullName;
    }

    private UUID entityServiceId(Filing filing) {
        if ( filing == null ) {
            return null;
        }
        ServiceMaster service = filing.getService();
        if ( service == null ) {
            return null;
        }
        UUID id = service.getId();
        if ( id == null ) {
            return null;
        }
        return id;
    }

    private String entityServiceName(Filing filing) {
        if ( filing == null ) {
            return null;
        }
        ServiceMaster service = filing.getService();
        if ( service == null ) {
            return null;
        }
        String name = service.getName();
        if ( name == null ) {
            return null;
        }
        return name;
    }
}
