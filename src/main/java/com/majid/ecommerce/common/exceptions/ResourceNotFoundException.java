package com.majid.ecommerce.common.exceptions;

import org.springframework.http.HttpStatus;

public class ResourceNotFoundException extends BusinessException{
    public ResourceNotFoundException(String message){
        super("RESOURCE_NOT_FOUND", HttpStatus.NOT_FOUND,message);
    }
    public ResourceNotFoundException(String resource,Object id){
        super("RESOUCE_NOT_FOUND",
                HttpStatus.NOT_FOUND," %s %s not found".formatted(resource,id),
                java.util.Map.of("resource",resource,"id",id));

    }
}
