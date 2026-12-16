package com.springboot.pharmaos.pharmaos_backend.service;

import com.springboot.pharmaos.pharmaos_backend.dto.BProductRequestDTO;
import com.springboot.pharmaos.pharmaos_backend.dto.BProductResponseDTO;
import com.springboot.pharmaos.pharmaos_backend.dto.MProductRequestDTO;
import com.springboot.pharmaos.pharmaos_backend.dto.MProductResponseDTO;
import com.springboot.pharmaos.pharmaos_backend.dto.projection.BrandComparisonProjection;
import com.springboot.pharmaos.pharmaos_backend.dto.projection.FactoryProductDetailProjection;
import com.springboot.pharmaos.pharmaos_backend.dto.projection.GenericMaterialSummaryProjection;
import com.springboot.pharmaos.pharmaos_backend.dto.projection.GenericSaltExplorationProjection;
import com.springboot.pharmaos.pharmaos_backend.entity.*;
import com.springboot.pharmaos.pharmaos_backend.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
@Transactional
public class ProductCatalogService {

    private final DynamicStockRecordRepository stockViewRepository;
    private final BProductRepository bProductRepository;
    private final MProductRepository mProductRepository;
    private final UserRepository userRepository;

    public ProductCatalogService(DynamicStockRecordRepository stockViewRepository,
                                 BProductRepository bProductRepository,
                                 MProductRepository mProductRepository,
                                 UserRepository userRepository) {
        this.stockViewRepository = stockViewRepository;
        this.bProductRepository = bProductRepository;
        this.mProductRepository = mProductRepository;
        this.userRepository = userRepository;
    }

    // =========================================================================
    // BRAND PRODUCT CATALOGUE MANAGEMENT
    // =========================================================================
    public BProductResponseDTO createBrandProduct(String authenticatedUserId, BProductRequestDTO dto) {
        UserDetails brandUser = userRepository.findById(authenticatedUserId)
                .orElseThrow(() -> new IllegalArgumentException("Brand user not found: " + authenticatedUserId));

        BProductDetails entity = new BProductDetails();
        entity.setId(new BProductDetailsId(authenticatedUserId, dto.productId()));
        entity.setBrand(brandUser);
        entity.setProductname(dto.productName());
        entity.setBrandname(dto.brandName());
        entity.setSaltcomposition(dto.saltComposition());
        entity.setDrugstrength(dto.drugStrength());
        entity.setDosageform(dto.dosageForm());
        entity.setTherapeuticcategory(dto.therapeuticCategory());
        entity.setUnitprice(dto.unitPrice());
        entity.setMinorderquantity(dto.minOrderQuantity());
        entity.setSchemedetails(dto.schemeDetails());
        entity.setIsavailable(dto.isAvailable() != null ? dto.isAvailable() : true);

        // Optional Registered Manufacturer Lookup
        if (dto.manufacturerId() != null && !dto.manufacturerId().isBlank()) {
            UserDetails mfgUser = userRepository.findById(dto.manufacturerId())
                    .orElseThrow(() -> new IllegalArgumentException("Registered Manufacturer not found: " + dto.manufacturerId()));
            entity.setManufacturer(mfgUser);
        } else {
            entity.setManufacturer(null);
        }

        BProductDetails saved = bProductRepository.save(entity);
        return mapToBProductResponseDTO(saved);
    }

    public BProductResponseDTO patchBrandProduct(String authenticatedUserId, String productId, BProductRequestDTO dto) {
        BProductDetailsId bId = new BProductDetailsId(authenticatedUserId, productId);
        BProductDetails product = bProductRepository.findById(bId)
                .orElseThrow(() -> new IllegalArgumentException("Brand product not found: " + productId));

        if (dto.productName() != null && !dto.productName().isBlank()) product.setProductname(dto.productName());
        if (dto.brandName() != null && !dto.brandName().isBlank()) product.setBrandname(dto.brandName());
        if (dto.saltComposition() != null) product.setSaltcomposition(dto.saltComposition());
        if (dto.drugStrength() != null) product.setDrugstrength(dto.drugStrength());
        if (dto.dosageForm() != null) product.setDosageform(dto.dosageForm());
        if (dto.therapeuticCategory() != null) product.setTherapeuticcategory(dto.therapeuticCategory());
        if (dto.productLogoUrl() != null) product.setProductlogourl(dto.productLogoUrl());
        if (dto.unitPrice() != null && dto.unitPrice().doubleValue() > 0) product.setUnitprice(dto.unitPrice());
        if (dto.minOrderQuantity() != null && dto.minOrderQuantity() > 0) product.setMinorderquantity(dto.minOrderQuantity());
        if (dto.schemeDetails() != null) product.setSchemedetails(dto.schemeDetails());
        if (dto.isAvailable() != null) product.setIsavailable(dto.isAvailable());

        if (dto.manufacturerId() != null) {
            UserDetails mfg = userRepository.findById(dto.manufacturerId()).orElse(null);
            product.setManufacturer(mfg);
        }

        BProductDetails updated = bProductRepository.save(product);
        return mapToBProductResponseDTO(updated);
    }

    @Transactional(readOnly = true)
    public List<BProductResponseDTO> getBrandProducts(String brandId) {
        return bProductRepository.findByIdBrandid(brandId).stream().map(this::mapToBProductResponseDTO).toList();
    }

    @Transactional(readOnly = true)
    public BProductResponseDTO getBrandProductById(String brandId, String productId) {
        BProductDetailsId bId = new BProductDetailsId(brandId, productId);
        BProductDetails product = bProductRepository.findById(bId)
                .orElseThrow(() -> new IllegalArgumentException("Brand product not found: " + productId));
        return mapToBProductResponseDTO(product);
    }

    // =========================================================================
    // MANUFACTURER PRODUCT CATALOGUE MANAGEMENT
    // =========================================================================

    public MProductResponseDTO createManufacturerProduct(String authenticatedUserId, MProductRequestDTO dto) {
        UserDetails seller = userRepository.findById(authenticatedUserId)
                .orElseThrow(() -> new IllegalArgumentException("User account not found: " + authenticatedUserId));

        if (seller.getRole() != UserRole.MANUFACTURER) {
            throw new IllegalArgumentException("Only MANUFACTURER accounts can register raw materials.");
        }
        if (!"ACTIVE".equalsIgnoreCase(seller.getAccountstatus())) {
            throw new IllegalStateException("Account must be ACTIVE to manage catalog.");
        }

        if (dto.productId() == null || dto.productId().isBlank()) {
            throw new IllegalArgumentException("Product ID is required.");
        }
        if (dto.productName() == null || dto.productName().isBlank()) {
            throw new IllegalArgumentException("Product name is required.");
        }
        if (dto.casNumber() == null || dto.casNumber().isBlank()) {
            throw new IllegalArgumentException("CAS number is required.");
        }
        if (dto.unitPrice() == null || dto.unitPrice().doubleValue() <= 0) {
            throw new IllegalArgumentException("Unit price must be greater than zero.");
        }

        MProductDetailsId mId = new MProductDetailsId(seller.getUserid(), dto.productId());
        if (mProductRepository.existsById(mId)) {
            throw new IllegalArgumentException("Product " + dto.productId() + " already exists under manufacturer " + seller.getUserid());
        }

        MProductDetails product = new MProductDetails();
        product.setId(mId);
        product.setManufacturer(seller);
        product.setProductname(dto.productName());
        product.setCasnumber(dto.casNumber());
        product.setDrugstrength(dto.drugStrength() != null ? dto.drugStrength() : "API Grade");
        product.setDosageform(dto.dosageForm() != null ? dto.dosageForm() : "Powder");
        product.setChemicalgrade(dto.chemicalGrade() != null ? dto.chemicalGrade() : "USP");
        product.setPuritypercentage(dto.purityPercentage() != null ? dto.purityPercentage() : new java.math.BigDecimal("99.00"));
        product.setUnitprice(dto.unitPrice());
        product.setMinorderquantity(dto.minOrderQuantity() != null && dto.minOrderQuantity() > 0 ? dto.minOrderQuantity() : 1);
        product.setLeadtimedays(dto.leadTimeDays() != null && dto.leadTimeDays() >= 0 ? dto.leadTimeDays() : 7);
        product.setRegulatorycertificates(dto.regulatoryCertificates());
        product.setAvailabilitystatus(dto.availabilityStatus() != null ? dto.availabilityStatus() : true);

        MProductDetails saved = mProductRepository.save(product);
        return mapToMResponse(saved);
    }

    public MProductResponseDTO patchManufacturerProduct(String authenticatedUserId, String productId, MProductRequestDTO dto) {
        MProductDetailsId mId = new MProductDetailsId(authenticatedUserId, productId);
        MProductDetails product = mProductRepository.findById(mId)
                .orElseThrow(() -> new IllegalArgumentException("Manufacturer product not found: " + productId));

        if (dto.productName() != null && !dto.productName().isBlank()) product.setProductname(dto.productName());
        if (dto.casNumber() != null && !dto.casNumber().isBlank()) product.setCasnumber(dto.casNumber());
        if (dto.drugStrength() != null) product.setDrugstrength(dto.drugStrength());
        if (dto.dosageForm() != null) product.setDosageform(dto.dosageForm());
        if (dto.chemicalGrade() != null) product.setChemicalgrade(dto.chemicalGrade());
        if (dto.purityPercentage() != null) product.setPuritypercentage(dto.purityPercentage());
        if (dto.unitPrice() != null && dto.unitPrice().doubleValue() > 0) product.setUnitprice(dto.unitPrice());
        if (dto.minOrderQuantity() != null && dto.minOrderQuantity() > 0) product.setMinorderquantity(dto.minOrderQuantity());
        if (dto.leadTimeDays() != null && dto.leadTimeDays() >= 0) product.setLeadtimedays(dto.leadTimeDays());
        if (dto.regulatoryCertificates() != null) product.setRegulatorycertificates(dto.regulatoryCertificates());
        if (dto.availabilityStatus() != null) product.setAvailabilitystatus(dto.availabilityStatus());

        MProductDetails updated = mProductRepository.save(product);
        return mapToMResponse(updated);
    }

    @Transactional(readOnly = true)
    public List<MProductResponseDTO> getManufacturerProducts(String manufacturerId) {
        return mProductRepository.findByIdManufacturerid(manufacturerId).stream().map(this::mapToMResponse).toList();
    }

    @Transactional(readOnly = true)
    public MProductResponseDTO getManufacturerProductById(String manufacturerId, String productId) {
        MProductDetailsId mId = new MProductDetailsId(manufacturerId, productId);
        MProductDetails product = mProductRepository.findById(mId)
                .orElseThrow(() -> new IllegalArgumentException("Manufacturer product not found: " + productId));
        return mapToMResponse(product);
    }

    // =========================================================================
    // MARKETPLACE READ-ONLY DISCOVERY QUERIES
    // =========================================================================

    @Transactional(readOnly = true)
    public List<GenericMaterialSummaryProjection> getGenericMaterialSummaries() {
        return stockViewRepository.findGenericMaterialSummaries();
    }

    @Transactional(readOnly = true)
    public List<FactoryProductDetailProjection> getFactoryOffersForProduct(String productName) {
        return stockViewRepository.findFactoryOffersForProduct(productName);
    }

    @Transactional(readOnly = true)
    public List<GenericSaltExplorationProjection> exploreProductsBySaltComposition() {
        return stockViewRepository.exploreProductsBySaltComposition();
    }

    @Transactional(readOnly = true)
    public List<BrandComparisonProjection> compareBrandsForFormulation(String saltComposition, Short drugStrength, String dosageForm) {
        return stockViewRepository.compareBrandsForFormulation(saltComposition, drugStrength, dosageForm);
    }

    @Transactional(readOnly = true)
    public Long checkAvailableStock(String productId) {
        return stockViewRepository.findAvailableQuantityByProductId(productId).orElse(0L);
    }

    // Helpers
    private BProductResponseDTO mapToBProductResponseDTO(BProductDetails b) {
        return new BProductResponseDTO(
                b.getId().getBrandid(),
                b.getId().getProductid(),
                b.getProductname(),
                b.getBrandname(),
                b.getSaltcomposition(),
                b.getDrugstrength(),
                b.getDosageform(),
                b.getTherapeuticcategory(),
                b.getManufacturer() != null ? b.getManufacturer().getUserid() : null,
                b.getProductlogourl(),
                b.getUnitprice(),
                b.getMinorderquantity(),
                b.getSchemedetails(),
                b.getAvailablequantity(),
                b.getIsavailable(),
                b.getCreatedat(),
                b.getUpdatedat()
        );
    }

    private MProductResponseDTO mapToMResponse(MProductDetails m) {
        return new MProductResponseDTO(
                m.getId().getManufacturerid(),
                m.getId().getProductid(),
                m.getProductname(),
                m.getCasnumber(),
                m.getDrugstrength(),
                m.getDosageform(),
                m.getChemicalgrade(),
                m.getPuritypercentage(),
                m.getUnitprice(),
                m.getMinorderquantity(),
                m.getAvailablequantity(),
                m.getAvailabilitystatus(),
                m.getLeadtimedays(),
                m.getRegulatorycertificates(),
                m.getCreatedat(),
                m.getUpdatedat()
        );
    }

    @Transactional(readOnly = true)
    public List<FactoryProductDetailProjection> getFactoryOffersBySpec(
            String casNumber, String chemicalGrade, BigDecimal purityPercentage, String dosageForm) {
        return stockViewRepository.findFactoryOffersBySpec(casNumber, chemicalGrade, purityPercentage, dosageForm);
    }

    @Transactional(readOnly = true)
    public Long checkAvailableStockForSeller(String sellerId, String productId) {
        return stockViewRepository.findAvailableQuantityBySellerAndProductId(sellerId, productId).orElse(0L);
    }

    @Transactional(readOnly = true)
    public List<DynamicStockRecordView> getLowStockAlertsForSeller(String sellerId) {
        return stockViewRepository.findLowStockProductsForSeller(sellerId);
    }

}