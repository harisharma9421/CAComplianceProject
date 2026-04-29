package com.smartca.mapper;

import com.smartca.dto.response.TenantResponse;
import com.smartca.entity.Tenant;
import javax.annotation.processing.Generated;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-04-24T01:41:59+0530",
    comments = "version: 1.5.5.Final, compiler: javac, environment: Java 17.0.18 (Amazon.com Inc.)"
)
@Component
public class TenantMapperImpl implements TenantMapper {

    @Override
    public TenantResponse toResponse(Tenant tenant) {
        if ( tenant == null ) {
            return null;
        }

        TenantResponse.TenantResponseBuilder tenantResponse = TenantResponse.builder();

        tenantResponse.id( tenant.getId() );
        tenantResponse.firmName( tenant.getFirmName() );
        tenantResponse.slug( tenant.getSlug() );
        tenantResponse.firmEmail( tenant.getFirmEmail() );
        tenantResponse.firmPhone( tenant.getFirmPhone() );
        tenantResponse.registrationNumber( tenant.getRegistrationNumber() );
        tenantResponse.gstNumber( tenant.getGstNumber() );
        tenantResponse.address( tenant.getAddress() );
        tenantResponse.city( tenant.getCity() );
        tenantResponse.state( tenant.getState() );
        tenantResponse.country( tenant.getCountry() );
        tenantResponse.postalCode( tenant.getPostalCode() );
        tenantResponse.website( tenant.getWebsite() );
        tenantResponse.status( tenant.getStatus() );
        tenantResponse.approvedAt( tenant.getApprovedAt() );
        tenantResponse.rejectionReason( tenant.getRejectionReason() );
        tenantResponse.createdAt( tenant.getCreatedAt() );

        return tenantResponse.build();
    }
}
