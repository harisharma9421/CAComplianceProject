package com.smartca.mapper;

import com.smartca.dto.response.TaskResponse;
import com.smartca.entity.ComplianceTask;
import com.smartca.entity.TaskAssignment;
import com.smartca.entity.User;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;

import java.util.List;

@Mapper(componentModel = "spring")
public interface TaskMapper {

    @Mapping(source = "tenant.id", target = "tenantId")
    @Mapping(source = "clientUser.id", target = "clientUserId")
    @Mapping(source = "clientUser.fullName", target = "clientName")
    @Mapping(source = "service.id", target = "serviceId")
    @Mapping(source = "service.name", target = "serviceName")
    @Mapping(target = "assignees", ignore = true)
    TaskResponse toResponse(ComplianceTask entity);

    @Named("fromAssignments")
    default List<TaskResponse.AssigneeSummary> fromAssignments(List<TaskAssignment> assignments) {
        if (assignments == null) return List.of();
        return assignments.stream().map(a -> {
            User u = a.getAssignee();
            return TaskResponse.AssigneeSummary.builder()
                    .userId(u.getId())
                    .fullName(u.getFullName())
                    .email(u.getEmail())
                    .build();
        }).toList();
    }
}
