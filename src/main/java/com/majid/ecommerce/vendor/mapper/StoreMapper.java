package com.majid.ecommerce.vendor.mapper;


import com.majid.ecommerce.vendor.dto.ApplyStoreRequest;
import com.majid.ecommerce.vendor.dto.UpdateStoreRequest;
import com.majid.ecommerce.vendor.dto.VendorResponse;
import com.majid.ecommerce.vendor.entity.Store;
import org.mapstruct.*;

@Mapper(componentModel = "spring",unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface StoreMapper {

    @Mapping(target = "storeId",ignore = true)
    @Mapping(target = "commissionRate",ignore = true)
    @Mapping(target = "user",ignore = true)
    @Mapping(target = "storeStatus",ignore = true)
    @Mapping(target = "createdAt",ignore = true)
    Store toEntity(ApplyStoreRequest request);

    VendorResponse toApplyVendorResponseDto(Store store, String accessToken);
    @Mapping(target = "accessToken",ignore = true)
    VendorResponse toApplyVendorResponseDto(Store store);


    @Mapping(target = "storeId",ignore = true)
    @Mapping(target = "user",ignore = true)
    @Mapping(target = "storeStatus",ignore = true)
    @Mapping(target = "commissionRate",ignore = true)
    @Mapping(target = "slug",ignore = true)
    @Mapping(target = "createdAt",ignore = true)
    void updateEntity(ApplyStoreRequest request, @MappingTarget Store store);


    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "storeId",ignore = true)
    @Mapping(target = "user",ignore = true)
    @Mapping(target = "storeStatus",ignore = true)
    @Mapping(target = "commissionRate",ignore = true)
    @Mapping(target = "createdAt",ignore = true)
    void updateStoreFromDto(UpdateStoreRequest request,@MappingTarget Store store );
}
