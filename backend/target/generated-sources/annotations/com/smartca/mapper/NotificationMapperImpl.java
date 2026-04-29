package com.smartca.mapper;

import com.smartca.dto.response.NotificationResponse;
import com.smartca.entity.Notification;
import javax.annotation.processing.Generated;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-04-24T01:41:59+0530",
    comments = "version: 1.5.5.Final, compiler: javac, environment: Java 17.0.18 (Amazon.com Inc.)"
)
@Component
public class NotificationMapperImpl implements NotificationMapper {

    @Override
    public NotificationResponse toResponse(Notification entity) {
        if ( entity == null ) {
            return null;
        }

        NotificationResponse.NotificationResponseBuilder notificationResponse = NotificationResponse.builder();

        notificationResponse.id( entity.getId() );
        notificationResponse.type( entity.getType() );
        notificationResponse.status( entity.getStatus() );
        notificationResponse.title( entity.getTitle() );
        notificationResponse.message( entity.getMessage() );
        notificationResponse.linkUrl( entity.getLinkUrl() );
        notificationResponse.referenceId( entity.getReferenceId() );
        notificationResponse.createdAt( entity.getCreatedAt() );

        return notificationResponse.build();
    }
}
