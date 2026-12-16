package com.springboot.pharmaos.pharmaos_backend.controller;

import com.springboot.pharmaos.pharmaos_backend.dto.BProductRequestDTO;
import com.springboot.pharmaos.pharmaos_backend.dto.BProductResponseDTO;
import com.springboot.pharmaos.pharmaos_backend.dto.MProductRequestDTO;
import com.springboot.pharmaos.pharmaos_backend.dto.MProductResponseDTO;
import com.springboot.pharmaos.pharmaos_backend.dto.projection.BrandComparisonProjection;
import com.springboot.pharmaos.pharmaos_backend.dto.projection.FactoryProductDetailProjection;
import com.springboot.pharmaos.pharmaos_backend.dto.projection.GenericMaterialSummaryProjection;
import com.springboot.pharmaos.pharmaos_backend.dto.projection.GenericSaltExplorationProjection;
import com.springboot.pharmaos.pharmaos_backend.entity.DynamicStockRecordView;
import com.springboot.pharmaos.pharmaos_backend.service.ProductCatalogService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/pharmaos1/products")
public class ProductCatalogController {

    private final ProductCatalogService productCatalogService;

    public ProductCatalogController(ProductCatalogService catalogService) {
        this.productCatalogService = catalogService;
    }

    // =========================================================================
    // BRAND CATALOGUE REST ENDPOINTS
    // =========================================================================

    @PostMapping("/brand")
    public ResponseEntity<BProductResponseDTO> createBrandProduct(
            Authentication authentication,
            @RequestBody BProductRequestDTO dto) {
        String authenticatedUserId = (String) authentication.getPrincipal();
        BProductResponseDTO response = productCatalogService.createBrandProduct(authenticatedUserId, dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PatchMapping("/brand/{productId}")
    public ResponseEntity<BProductResponseDTO> patchBrandProduct(
            Authentication authentication,
            @PathVariable("productId") String productId,
            @RequestBody BProductRequestDTO dto) {
        String authenticatedUserId = (String) authentication.getPrincipal();
        BProductResponseDTO response = productCatalogService.patchBrandProduct(authenticatedUserId, productId, dto);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/brand")
    public ResponseEntity<List<BProductResponseDTO>> getBrandProducts(Authentication authentication) {
        String authenticatedUserId = (String) authentication.getPrincipal();
        return ResponseEntity.ok(productCatalogService.getBrandProducts(authenticatedUserId));
    }

    @GetMapping("/brand/{productId}")
    public ResponseEntity<BProductResponseDTO> getBrandProductById(
            Authentication authentication,
            @PathVariable("productId") String productId) {
        String authenticatedUserId = (String) authentication.getPrincipal();
        return ResponseEntity.ok(productCatalogService.getBrandProductById(authenticatedUserId, productId));
    }

    // =========================================================================
    // MANUFACTURER CATALOGUE REST ENDPOINTS
    // =========================================================================

    @PostMapping("/manufacturer")
    public ResponseEntity<MProductResponseDTO> createManufacturerProduct(
            Authentication authentication,
            @RequestBody MProductRequestDTO dto) {
        String authenticatedUserId = (String) authentication.getPrincipal();
        MProductResponseDTO response = productCatalogService.createManufacturerProduct(authenticatedUserId, dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PatchMapping("/manufacturer/{productId}")
    public ResponseEntity<MProductResponseDTO> patchManufacturerProduct(
            Authentication authentication,
            @PathVariable("productId") String productId,
            @RequestBody MProductRequestDTO dto) {
        String authenticatedUserId = (String) authentication.getPrincipal();
        MProductResponseDTO response = productCatalogService.patchManufacturerProduct(authenticatedUserId, productId, dto);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/manufacturer")
    public ResponseEntity<List<MProductResponseDTO>> getManufacturerProducts(Authentication authentication) {
        String authenticatedUserId = (String) authentication.getPrincipal();
        return ResponseEntity.ok(productCatalogService.getManufacturerProducts(authenticatedUserId));
    }

    @GetMapping("/manufacturer/{productId}")
    public ResponseEntity<MProductResponseDTO> getManufacturerProductById(
            Authentication authentication,
            @PathVariable("productId") String productId) {
        String authenticatedUserId = (String) authentication.getPrincipal();
        return ResponseEntity.ok(productCatalogService.getManufacturerProductById(authenticatedUserId, productId));
    }

    // =========================================================================
    // MARKETPLACE DISCOVERY & STOCK CHECK ENDPOINTS
    // =========================================================================

    @GetMapping("/generic-materials")
    public ResponseEntity<List<GenericMaterialSummaryProjection>> getGenericMaterialSummaries() {
        return ResponseEntity.ok(productCatalogService.getGenericMaterialSummaries());
    }

    @GetMapping("/factory-offers")
    public ResponseEntity<List<FactoryProductDetailProjection>> getFactoryOffers(@RequestParam("productName") String productName) {
        return ResponseEntity.ok(productCatalogService.getFactoryOffersForProduct(productName));
    }

    @GetMapping("/salt-exploration")//product exploration
    public ResponseEntity<List<GenericSaltExplorationProjection>> exploreProductsBySaltComposition() {
        return ResponseEntity.ok(productCatalogService.exploreProductsBySaltComposition());
    }

    @GetMapping("/brand-comparison")
    public ResponseEntity<List<BrandComparisonProjection>> compareBrands(
            @RequestParam("saltComposition") String saltComposition,
            @RequestParam("drugStrength") Short drugStrength,
            @RequestParam("dosageForm") String dosageForm) {
        return ResponseEntity.ok(productCatalogService.compareBrandsForFormulation(saltComposition, drugStrength, dosageForm));
    }

    @GetMapping("/{productId}/available-stock")
    public ResponseEntity<Map<String, Object>> getAvailableStock(@PathVariable("productId") String productId) {
        Long availableStock = productCatalogService.checkAvailableStock(productId);
        return ResponseEntity.ok(Map.of(
                "productId", productId,
                "availableQuantity", availableStock
        ));
    }


    @GetMapping("/factory-offers-by-spec")
    public ResponseEntity<List<FactoryProductDetailProjection>> getFactoryOffersBySpec(
            @RequestParam(name = "casNumber", required = false) String casNumber,
            @RequestParam(name = "chemicalGrade", required = false) String chemicalGrade,
            @RequestParam(name = "purityPercentage", required = false) BigDecimal purityPercentage,
            @RequestParam(name = "dosageForm", required = false) String dosageForm) {
        List<FactoryProductDetailProjection> offers = productCatalogService.getFactoryOffersBySpec(
                casNumber, chemicalGrade, purityPercentage, dosageForm
        );
        return ResponseEntity.ok(offers);
    }

    @GetMapping("/seller-stock")
    public ResponseEntity<Map<String, Object>> getSellerAvailableStock(
            @RequestParam("sellerId") String sellerId,
            @RequestParam("productId") String productId) {
        Long qty = productCatalogService.checkAvailableStockForSeller(sellerId, productId);
        return ResponseEntity.ok(Map.of("sellerId", sellerId, "productId", productId, "availableQuantity", qty));
    }

    @GetMapping("/low-stock-alerts")
    public ResponseEntity<List<DynamicStockRecordView>> getLowStockAlerts(Authentication authentication) {
        String authenticatedUserId = (String) authentication.getPrincipal();
        return ResponseEntity.ok(productCatalogService.getLowStockAlertsForSeller(authenticatedUserId));
    }
}

    //Add/Update Brand Products
//    @PostMapping("/brand/offers")
//    public ResponseEntity<BProductDetails> addOrUpdateBrandOffer(@RequestBody BProductDetails bProduct) {
//        BProductDetails savedProduct = productCatalogService.saveOrUpdateBrandProduct(bProduct);
//        return ResponseEntity.status(HttpStatus.CREATED).body(savedProduct);
//    }
//
//    //Add/Update Manufacturer Products
//    @PostMapping("/manufacturer/offers")
//    public ResponseEntity<MProductDetails> addOrUpdateManufacturerOffer(@RequestBody MProductDetails mProduct) {
//        MProductDetails savedProduct = productCatalogService.saveOrUpdateManufacturerProduct(mProduct);
//        return ResponseEntity.status(HttpStatus.CREATED).body(savedProduct);
//    }
//
//}