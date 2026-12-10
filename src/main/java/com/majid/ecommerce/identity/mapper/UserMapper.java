package com.majid.ecommerce.identity.mapper;


import com.majid.ecommerce.identity.dto.RegisterUserRequest;
import com.majid.ecommerce.identity.dto.UserDto;
import com.majid.ecommerce.identity.entity.User;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring",unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface UserMapper {
    UserDto toDto(User user);
    @Mapping(target = "userId",ignore = true)
    @Mapping(target = "isVerified",ignore = true)
    @Mapping(target = "roles",ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    User toEntity(RegisterUserRequest request);
}
