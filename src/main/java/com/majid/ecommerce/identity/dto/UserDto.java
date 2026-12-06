package com.majid.ecommerce.identity.dto;

import java.util.List;

public record UserDto (
    Long  userId,
    String  firstName,
    String  email,
    boolean isVarified
){}
