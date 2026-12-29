package com.majid.ecommerce.store.mapper;


import com.majid.ecommerce.catalog.api.PurchasableVariant;
import com.majid.ecommerce.catalog.entity.ProductVariant;
import com.majid.ecommerce.store.api.ApplyStoreRequest;
import com.majid.ecommerce.store.api.StoreSummary;
import com.majid.ecommerce.store.api.UpdateStoreRequest;
import com.majid.ecommerce.store.api.VendorResponse;
import com.majid.ecommerce.store.entity.Store;
import org.mapstruct.*;

@Mapper(componentModel = "spring",unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface StoreMapper {

    @Mapping(target = "storeId",ignore = true)
    @Mapping(target = "commissionRate",ignore = true)
    @Mapping(target = "userId",ignore = true)
    @Mapping(target = "storeStatus",ignore = true)
    @Mapping(target = "createdAt",ignore = true)
    Store toEntity(ApplyStoreRequest request);

    VendorResponse toApplyVendorResponseDto(Store store);


    @Mapping(target = "storeId",ignore = true)
    @Mapping(target = "userId",ignore = true)
    @Mapping(target = "storeStatus",ignore = true)
    @Mapping(target = "commissionRate",ignore = true)
    @Mapping(target = "slug",ignore = true)
    @Mapping(target = "createdAt",ignore = true)
    void updateEntity(ApplyStoreRequest request, @MappingTarget Store store);


    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "storeId",ignore = true)
    @Mapping(target = "userId",ignore = true)
    @Mapping(target = "storeStatus",ignore = true)
    @Mapping(target = "commissionRate",ignore = true)
    @Mapping(target = "createdAt",ignore = true)
    void updateStoreFromDto(UpdateStoreRequest request,@MappingTarget Store store );

    StoreSummary toStoreSummayDto(Store store);


}
