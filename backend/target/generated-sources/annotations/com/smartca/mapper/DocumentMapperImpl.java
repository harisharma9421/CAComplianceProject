package com.smartca.mapper;

import com.smartca.dto.response.DocumentResponse;
import com.smartca.entity.Document;
import com.smartca.entity.ServiceMaster;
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
public class DocumentMapperImpl implements DocumentMapper {

    @Override
    public DocumentResponse toResponse(Document entity) {
        if ( entity == null ) {
            return null;
        }

        DocumentResponse.DocumentResponseBuilder documentResponse = DocumentResponse.builder();

        documentResponse.tenantId( entityTenantId( entity ) );
        documentResponse.tenantName( entityTenantFirmName( entity ) );
        documentResponse.clientUserId( entityClientUserId( entity ) );
        documentResponse.clientName( entityClientUserFullName( entity ) );
        documentResponse.serviceId( entityServiceId( entity ) );
        documentResponse.serviceName( entityServiceName( entity ) );
        documentResponse.id( entity.getId() );
        documentResponse.title( entity.getTitle() );
        documentResponse.description( entity.getDescription() );
        documentResponse.originalFilename( entity.getOriginalFilename() );
        documentResponse.contentType( entity.getContentType() );
        documentResponse.fileSize( entity.getFileSize() );
        documentResponse.status( entity.getStatus() );
        documentResponse.currentVersion( entity.getCurrentVersion() );
        documentResponse.reviewedNotes( entity.getReviewedNotes() );
        documentResponse.createdAt( entity.getCreatedAt() );
        documentResponse.updatedAt( entity.getUpdatedAt() );

        return documentResponse.build();
    }

    private UUID entityTenantId(Document document) {
        if ( document == null ) {
            return null;
        }
        Tenant tenant = document.getTenant();
        if ( tenant == null ) {
            return null;
        }
        UUID id = tenant.getId();
        if ( id == null ) {
            return null;
        }
        return id;
    }

    private String entityTenantFirmName(Document document) {
        if ( document == null ) {
            return null;
        }
        Tenant tenant = document.getTenant();
        if ( tenant == null ) {
            return null;
        }
        String firmName = tenant.getFirmName();
        if ( firmName == null ) {
            return null;
        }
        return firmName;
    }

    private UUID entityClientUserId(Document document) {
        if ( document == null ) {
            return null;
        }
        User clientUser = document.getClientUser();
        if ( clientUser == null ) {
            return null;
        }
        UUID id = clientUser.getId();
        if ( id == null ) {
            return null;
        }
        return id;
    }

    private String entityClientUserFullName(Document document) {
        if ( document == null ) {
            return null;
        }
        User clientUser = document.getClientUser();
        if ( clientUser == null ) {
            return null;
        }
        String fullName = clientUser.getFullName();
        if ( fullName == null ) {
            return null;
        }
        return fullName;
    }

    private UUID entityServiceId(Document document) {
        if ( document == null ) {
            return null;
        }
        ServiceMaster service = document.getService();
        if ( service == null ) {
            return null;
        }
        UUID id = service.getId();
        if ( id == null ) {
            return null;
        }
        return id;
    }

    private String entityServiceName(Document document) {
        if ( document == null ) {
            return null;
        }
        ServiceMaster service = document.getService();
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
