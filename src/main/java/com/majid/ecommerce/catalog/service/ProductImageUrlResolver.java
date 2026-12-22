package com.majid.ecommerce.catalog.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class ProductImageUrlResolver {
    private final String cdnBaseUrl;

    public ProductImageUrlResolver(@Value("${spring.app.storage.cloud-front.cdn-base-url}")String cdnBaseUrl ){
        this.cdnBaseUrl = cdnBaseUrl.endsWith("/") ? cdnBaseUrl.substring(0, cdnBaseUrl.length() - 1) : cdnBaseUrl;
    }
    public String resolve(String objectKey) {
        if(objectKey==null || objectKey.isBlank()){
            return  null;
        }
        return cdnBaseUrl + "/" + objectKey;
    }
}
