package com.smartca.mapper;

import com.smartca.dto.response.TaskResponse;
import com.smartca.entity.ComplianceTask;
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
public class TaskMapperImpl implements TaskMapper {

    @Override
    public TaskResponse toResponse(ComplianceTask entity) {
        if ( entity == null ) {
            return null;
        }

        TaskResponse.TaskResponseBuilder taskResponse = TaskResponse.builder();

        taskResponse.tenantId( entityTenantId( entity ) );
        taskResponse.clientUserId( entityClientUserId( entity ) );
        taskResponse.clientName( entityClientUserFullName( entity ) );
        taskResponse.serviceId( entityServiceId( entity ) );
        taskResponse.serviceName( entityServiceName( entity ) );
        taskResponse.id( entity.getId() );
        taskResponse.title( entity.getTitle() );
        taskResponse.description( entity.getDescription() );
        taskResponse.status( entity.getStatus() );
        taskResponse.priority( entity.getPriority() );
        taskResponse.dueDate( entity.getDueDate() );
        taskResponse.progressPercent( entity.getProgressPercent() );
        taskResponse.completionNotes( entity.getCompletionNotes() );
        taskResponse.createdAt( entity.getCreatedAt() );
        taskResponse.updatedAt( entity.getUpdatedAt() );

        return taskResponse.build();
    }

    private UUID entityTenantId(ComplianceTask complianceTask) {
        if ( complianceTask == null ) {
            return null;
        }
        Tenant tenant = complianceTask.getTenant();
        if ( tenant == null ) {
            return null;
        }
        UUID id = tenant.getId();
        if ( id == null ) {
            return null;
        }
        return id;
    }

    private UUID entityClientUserId(ComplianceTask complianceTask) {
        if ( complianceTask == null ) {
            return null;
        }
        User clientUser = complianceTask.getClientUser();
        if ( clientUser == null ) {
            return null;
        }
        UUID id = clientUser.getId();
        if ( id == null ) {
            return null;
        }
        return id;
    }

    private String entityClientUserFullName(ComplianceTask complianceTask) {
        if ( complianceTask == null ) {
            return null;
        }
        User clientUser = complianceTask.getClientUser();
        if ( clientUser == null ) {
            return null;
        }
        String fullName = clientUser.getFullName();
        if ( fullName == null ) {
            return null;
        }
        return fullName;
    }

    private UUID entityServiceId(ComplianceTask complianceTask) {
        if ( complianceTask == null ) {
            return null;
        }
        ServiceMaster service = complianceTask.getService();
        if ( service == null ) {
            return null;
        }
        UUID id = service.getId();
        if ( id == null ) {
            return null;
        }
        return id;
    }

    private String entityServiceName(ComplianceTask complianceTask) {
        if ( complianceTask == null ) {
            return null;
        }
        ServiceMaster service = complianceTask.getService();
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
