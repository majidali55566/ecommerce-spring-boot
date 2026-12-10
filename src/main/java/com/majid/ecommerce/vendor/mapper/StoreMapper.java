package com.majid.ecommerce.vendor.mapper;


import com.majid.ecommerce.vendor.dto.ApplyVendorRequest;
import com.majid.ecommerce.vendor.dto.UpdateStoreRequest;
import com.majid.ecommerce.vendor.dto.VendorResponse;
import com.majid.ecommerce.vendor.entity.Store;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring",unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface StoreMapper {

    @Mapping(target = "storeId",ignore = true)
    @Mapping(target = "commissionRate",ignore = true)
    @Mapping(target = "user",ignore = true)
    @Mapping(target = "storeStatus",ignore = true)
    @Mapping(target = "createdAt",ignore = true)
    Store toEntity(ApplyVendorRequest request);

    VendorResponse toApplyVendorResponseDto(Store store, String accessToken);
    @Mapping(target = "accessToken",ignore = true)
    VendorResponse toApplyVendorResponseDto(Store store);


    @Mapping(target = "storeId",ignore = true)
    @Mapping(target = "user",ignore = true)
    @Mapping(target = "storeStatus",ignore = true)
    @Mapping(target = "commissionRate",ignore = true)
    @Mapping(target = "slug",ignore = true)
    @Mapping(target = "createdAt",ignore = true)
    void updateEntity(ApplyVendorRequest request, @MappingTarget Store store);


}
