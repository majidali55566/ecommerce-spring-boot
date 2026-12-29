package com.majid.ecommerce.catalog.service;

import com.majid.ecommerce.catalog.api.CatalogQuery;
import com.majid.ecommerce.catalog.api.PurchasableVariant;
import com.majid.ecommerce.catalog.dto.ProductStatus;
import com.majid.ecommerce.catalog.dto.VariantStatus;
import com.majid.ecommerce.catalog.mapper.ProductMapper;
import com.majid.ecommerce.catalog.repository.VariantRepository;
import com.majid.ecommerce.common.exceptions.ResourceNotFoundException;
import com.majid.ecommerce.store.api.StoreQuery;
import com.majid.ecommerce.store.api.StoreSummary;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CatalogQueryService implements CatalogQuery {
    private final VariantRepository variantRepository;
    private final StoreQuery storeQuery;
    private final ProductMapper productMapper;
    @Override
    public PurchasableVariant getPurchasableVariant(Long variantId) {
        var variant = variantRepository.findById(variantId).
                orElseThrow(() -> new ResourceNotFoundException("Variant not found"));
       StoreSummary store= storeQuery.getActiveStore(variant.getStoreId())
                .orElseThrow(() -> new ResourceNotFoundException("Store not found"));
       if(!variant.getStoreId().equals(store.storeId())){
           throw new IllegalArgumentException("In Active item");
       }
        variantRepository.findActiveVariantWithProduct
                (variantId, VariantStatus.ACTIVE, ProductStatus.ACTIVE);

      return productMapper.toPurchasableVariantDto(variant);
    }

    @Override
    public List<PurchasableVariant> getPurchasableVariants(Collection<Long> variantIds) {
        return List.of();
    }
}
