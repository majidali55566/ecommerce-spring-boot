package com.majid.ecommerce.identity.mapper;


import com.majid.ecommerce.identity.dto.RegisterUserRequest;
import com.majid.ecommerce.identity.dto.UserDto;
import com.majid.ecommerce.identity.entity.User;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface UserMapper {
    UserDto toDto(User user);
    User toEntity(RegisterUserRequest request);
}
