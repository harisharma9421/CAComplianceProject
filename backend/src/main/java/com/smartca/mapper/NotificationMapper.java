package com.smartca.mapper;

import com.smartca.dto.response.NotificationResponse;
import com.smartca.entity.Notification;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface NotificationMapper {
    NotificationResponse toResponse(Notification entity);
}
