package com.smartca.mapper;

import com.smartca.dto.response.UserResponse;
import com.smartca.entity.User;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface UserMapper {

    @Mapping(source = "tenant.id", target = "tenantId")
    @Mapping(source = "tenant.firmName", target = "tenantName")
    UserResponse toResponse(User user);
}
