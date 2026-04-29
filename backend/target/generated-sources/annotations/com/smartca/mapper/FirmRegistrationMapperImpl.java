package com.smartca.mapper;

import com.smartca.dto.response.FirmRegistrationResponse;
import com.smartca.entity.FirmRegistrationRequest;
import com.smartca.entity.Tenant;
import java.util.UUID;
import javax.annotation.processing.Generated;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-04-24T01:41:59+0530",
    comments = "version: 1.5.5.Final, compiler: javac, environment: Java 17.0.18 (Amazon.com Inc.)"
)
@Component
public class FirmRegistrationMapperImpl implements FirmRegistrationMapper {

    @Override
    public FirmRegistrationResponse toResponse(FirmRegistrationRequest entity) {
        if ( entity == null ) {
            return null;
        }

        FirmRegistrationResponse.FirmRegistrationResponseBuilder firmRegistrationResponse = FirmRegistrationResponse.builder();

        firmRegistrationResponse.createdTenantId( entityCreatedTenantId( entity ) );
        firmRegistrationResponse.id( entity.getId() );
        firmRegistrationResponse.firmName( entity.getFirmName() );
        firmRegistrationResponse.firmEmail( entity.getFirmEmail() );
        firmRegistrationResponse.firmPhone( entity.getFirmPhone() );
        firmRegistrationResponse.adminFullName( entity.getAdminFullName() );
        firmRegistrationResponse.adminEmail( entity.getAdminEmail() );
        firmRegistrationResponse.registrationNumber( entity.getRegistrationNumber() );
        firmRegistrationResponse.gstNumber( entity.getGstNumber() );
        firmRegistrationResponse.address( entity.getAddress() );
        firmRegistrationResponse.city( entity.getCity() );
        firmRegistrationResponse.state( entity.getState() );
        firmRegistrationResponse.country( entity.getCountry() );
        firmRegistrationResponse.postalCode( entity.getPostalCode() );
        firmRegistrationResponse.website( entity.getWebsite() );
        firmRegistrationResponse.status( entity.getStatus() );
        firmRegistrationResponse.rejectionReason( entity.getRejectionReason() );
        firmRegistrationResponse.reviewedAt( entity.getReviewedAt() );
        firmRegistrationResponse.createdAt( entity.getCreatedAt() );

        return firmRegistrationResponse.build();
    }

    private UUID entityCreatedTenantId(FirmRegistrationRequest firmRegistrationRequest) {
        if ( firmRegistrationRequest == null ) {
            return null;
        }
        Tenant createdTenant = firmRegistrationRequest.getCreatedTenant();
        if ( createdTenant == null ) {
            return null;
        }
        UUID id = createdTenant.getId();
        if ( id == null ) {
            return null;
        }
        return id;
    }
}
