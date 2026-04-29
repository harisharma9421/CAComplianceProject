package com.smartca.mapper;

import com.smartca.dto.response.UserResponse;
import com.smartca.entity.Tenant;
import com.smartca.entity.User;
import java.util.UUID;
import javax.annotation.processing.Generated;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-04-24T01:41:59+0530",
    comments = "version: 1.5.5.Final, compiler: javac, environment: Java 17.0.18 (Amazon.com Inc.)"
)
@Component
public class UserMapperImpl implements UserMapper {

    @Override
    public UserResponse toResponse(User user) {
        if ( user == null ) {
            return null;
        }

        UserResponse.UserResponseBuilder userResponse = UserResponse.builder();

        userResponse.tenantId( userTenantId( user ) );
        userResponse.tenantName( userTenantFirmName( user ) );
        userResponse.id( user.getId() );
        userResponse.fullName( user.getFullName() );
        userResponse.email( user.getEmail() );
        userResponse.phone( user.getPhone() );
        userResponse.role( user.getRole() );
        userResponse.active( user.getActive() );
        userResponse.emailVerified( user.getEmailVerified() );
        userResponse.lastLoginAt( user.getLastLoginAt() );
        userResponse.createdAt( user.getCreatedAt() );

        return userResponse.build();
    }

    private UUID userTenantId(User user) {
        if ( user == null ) {
            return null;
        }
        Tenant tenant = user.getTenant();
        if ( tenant == null ) {
            return null;
        }
        UUID id = tenant.getId();
        if ( id == null ) {
            return null;
        }
        return id;
    }

    private String userTenantFirmName(User user) {
        if ( user == null ) {
            return null;
        }
        Tenant tenant = user.getTenant();
        if ( tenant == null ) {
            return null;
        }
        String firmName = tenant.getFirmName();
        if ( firmName == null ) {
            return null;
        }
        return firmName;
    }
}
