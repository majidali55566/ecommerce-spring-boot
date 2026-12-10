package com.majid.ecommerce.identity.dto;




public record UserDto (
    Long  userId,
    String  firstName,
    String  email,
    boolean isVerified
){}
