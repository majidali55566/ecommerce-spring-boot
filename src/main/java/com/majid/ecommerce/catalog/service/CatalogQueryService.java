package com.majid.ecommerce.catalog.service;

import com.majid.ecommerce.catalog.api.CatalogQuery;
import com.majid.ecommerce.catalog.api.PurchasableVariant;
import com.majid.ecommerce.catalog.dto.ProductStatus;
import com.majid.ecommerce.catalog.dto.VariantStatus;
import com.majid.ecommerce.catalog.exception.ProductNotActiveException;
import com.majid.ecommerce.catalog.exception.SelfPurchaseForbiddenException;
import com.majid.ecommerce.catalog.exception.VariantNotActiveException;
import com.majid.ecommerce.catalog.exception.VariantNotFoundException;
import com.majid.ecommerce.catalog.mapper.ProductMapper;
import com.majid.ecommerce.catalog.repository.VariantRepository;
import com.majid.ecommerce.store.api.StoreQuery;
import com.majid.ecommerce.store.api.StoreSummary;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.List;
import java.util.Objects;

@Service
@RequiredArgsConstructor
public class CatalogQueryService implements CatalogQuery {
    private final VariantRepository variantRepository;
    private final StoreQuery storeQuery;
    private final ProductMapper productMapper;

    @Override
    public PurchasableVariant getPurchasableVariant(Long variantId) {
        var variant = variantRepository.findVariantWithProduct(
                        variantId)
                .orElseThrow(() -> new VariantNotFoundException(variantId));
        if(variant.getStatus()!=VariantStatus.ACTIVE)
            throw new VariantNotActiveException(variantId);
        if(variant.getProduct().getStatus()!=ProductStatus.ACTIVE)
            throw new ProductNotActiveException(variant.getProduct().getProductId());

        storeQuery.getActiveStore(variant.getStoreId());

        return productMapper.toPurchasableVariantDto(variant);
    }

    @Override
    public PurchasableVariant getPurchasableVariantForUser(Long variantId, Long userId) {
        var variant = variantRepository.findVariantWithProduct(
                        variantId)
                .orElseThrow(() -> new VariantNotFoundException(variantId));
        if(variant.getStatus()!=VariantStatus.ACTIVE)
            throw new VariantNotActiveException(variantId);
        if(variant.getProduct().getStatus()!=ProductStatus.ACTIVE)
            throw new ProductNotActiveException(variant.getProduct().getProductId());

       StoreSummary store= storeQuery.getActiveStore(variant.getStoreId());

        if (Objects.equals(store.userId(),userId)) {
            throw new SelfPurchaseForbiddenException();
        }
        return productMapper.toPurchasableVariantDto(variant);
    }

    @Override
    public List<PurchasableVariant> getPurchasableVariants(Collection<Long> variantIds) {
        return List.of();
    }
}
