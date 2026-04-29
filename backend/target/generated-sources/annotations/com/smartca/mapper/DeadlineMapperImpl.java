package com.smartca.mapper;

import com.smartca.dto.response.DeadlineResponse;
import com.smartca.entity.ComplianceTask;
import com.smartca.entity.Deadline;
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
public class DeadlineMapperImpl implements DeadlineMapper {

    @Override
    public DeadlineResponse toResponse(Deadline entity) {
        if ( entity == null ) {
            return null;
        }

        DeadlineResponse.DeadlineResponseBuilder deadlineResponse = DeadlineResponse.builder();

        deadlineResponse.tenantId( entityTenantId( entity ) );
        deadlineResponse.taskId( entityTaskId( entity ) );
        deadlineResponse.clientUserId( entityClientUserId( entity ) );
        deadlineResponse.id( entity.getId() );
        deadlineResponse.title( entity.getTitle() );
        deadlineResponse.description( entity.getDescription() );
        deadlineResponse.dueDate( entity.getDueDate() );
        deadlineResponse.reminderDaysBefore( entity.getReminderDaysBefore() );
        deadlineResponse.completed( entity.getCompleted() );

        return deadlineResponse.build();
    }

    private UUID entityTenantId(Deadline deadline) {
        if ( deadline == null ) {
            return null;
        }
        Tenant tenant = deadline.getTenant();
        if ( tenant == null ) {
            return null;
        }
        UUID id = tenant.getId();
        if ( id == null ) {
            return null;
        }
        return id;
    }

    private UUID entityTaskId(Deadline deadline) {
        if ( deadline == null ) {
            return null;
        }
        ComplianceTask task = deadline.getTask();
        if ( task == null ) {
            return null;
        }
        UUID id = task.getId();
        if ( id == null ) {
            return null;
        }
        return id;
    }

    private UUID entityClientUserId(Deadline deadline) {
        if ( deadline == null ) {
            return null;
        }
        User clientUser = deadline.getClientUser();
        if ( clientUser == null ) {
            return null;
        }
        UUID id = clientUser.getId();
        if ( id == null ) {
            return null;
        }
        return id;
    }
}
