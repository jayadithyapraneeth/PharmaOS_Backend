package com.springboot.pharmaos.pharmaos_backend.service;

import com.springboot.pharmaos.pharmaos_backend.dto.projection.BrandComparisonProjection;
import com.springboot.pharmaos.pharmaos_backend.dto.projection.FactoryProductDetailProjection;
import com.springboot.pharmaos.pharmaos_backend.dto.projection.GenericMaterialSummaryProjection;
import com.springboot.pharmaos.pharmaos_backend.dto.projection.GenericSaltExplorationProjection;
import com.springboot.pharmaos.pharmaos_backend.entity.BProductDetails;
import com.springboot.pharmaos.pharmaos_backend.entity.MProductDetails;
import com.springboot.pharmaos.pharmaos_backend.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional(readOnly = true)
public class ProductCatalogService {

    private final DynamicStockRecordRepository stockViewRepository;
    private final BProductRepository bProductRepository;
    private final MProductRepository mProductRepository;

    public ProductCatalogService(DynamicStockRecordRepository stockViewRepository, BProductRepository bProductRepository, MProductRepository mProductRepository) {
        this.stockViewRepository = stockViewRepository;
        this.bProductRepository = bProductRepository;
        this.mProductRepository = mProductRepository;
    }

    // Strategy 1: Generic materials summary for Brand users
    public List<GenericMaterialSummaryProjection> getGenericMaterialSummaries() {
        return stockViewRepository.findGenericMaterialSummaries();
    }

    // Strategy 2: Factory offers for a generic material
    public List<FactoryProductDetailProjection> getFactoryOffersForProduct(String productName) {
        return stockViewRepository.findFactoryOffersForProduct(productName);
    }

    // Strategy 3: Salt composition exploration for Stockist users
    public List<GenericSaltExplorationProjection> exploreProductsBySaltComposition() {
        return stockViewRepository.exploreProductsBySaltComposition();
    }

    // Strategy 4: Brand deal comparison for a clicked salt, strength, and form
    public List<BrandComparisonProjection> compareBrandsForFormulation(String saltComposition, Short drugStrength, String dosageForm) {
        return stockViewRepository.compareBrandsForFormulation(saltComposition, drugStrength, dosageForm);
    }

    // Strategy 5: Dynamic available quantity lookup
    public Long checkAvailableStock(String productId) {
        return stockViewRepository.findAvailableQuantityByProductId(productId).orElse(0L);
    }

    public Optional<BProductDetails> getBrandProductById(String productId) {
        return bProductRepository.findById(productId);
    }

    public Optional<MProductDetails> getManufacturerProductById(String productId) {
        return mProductRepository.findById(productId);
    }

    @Transactional
    public BProductDetails saveOrUpdateBrandProduct(BProductDetails bProduct) {
        return bProductRepository.save(bProduct);
    }

    @Transactional
    public MProductDetails saveOrUpdateManufacturerProduct(MProductDetails mProduct) {
        return mProductRepository.save(mProduct);
    }
}