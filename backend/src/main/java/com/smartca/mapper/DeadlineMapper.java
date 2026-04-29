package com.smartca.mapper;

import com.smartca.dto.response.DeadlineResponse;
import com.smartca.entity.Deadline;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface DeadlineMapper {

    @Mapping(source = "tenant.id", target = "tenantId")
    @Mapping(source = "task.id", target = "taskId")
    @Mapping(source = "clientUser.id", target = "clientUserId")
    DeadlineResponse toResponse(Deadline entity);
}
