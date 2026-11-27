package com.springboot.pharmaos.pharmaos_backend.controller;

import com.springboot.pharmaos.pharmaos_backend.dto.projection.BrandComparisonProjection;
import com.springboot.pharmaos.pharmaos_backend.dto.projection.FactoryProductDetailProjection;
import com.springboot.pharmaos.pharmaos_backend.dto.projection.GenericMaterialSummaryProjection;
import com.springboot.pharmaos.pharmaos_backend.dto.projection.GenericSaltExplorationProjection;
import com.springboot.pharmaos.pharmaos_backend.entity.BProductDetails;
import com.springboot.pharmaos.pharmaos_backend.entity.MProductDetails;
import com.springboot.pharmaos.pharmaos_backend.service.ProductCatalogService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/pharmaos1/products")
public class ProductCatalogController {

    private final ProductCatalogService catalogService;

    public ProductCatalogController(ProductCatalogService catalogService) {
        this.catalogService = catalogService;
    }

    // Endpoint for Brand role: Generic material bulk availability check
    @GetMapping("/generic-materials")
    public ResponseEntity<List<GenericMaterialSummaryProjection>> getGenericMaterialSummaries() {
        return ResponseEntity.ok(catalogService.getGenericMaterialSummaries());
    }

    // Endpoint for Brand role: Factory offers for a generic material name
    @GetMapping("/factory-offers")//or manufacturers offers
    public ResponseEntity<List<FactoryProductDetailProjection>> getFactoryOffers(@RequestParam("productName") String productName) {
        return ResponseEntity.ok(catalogService.getFactoryOffersForProduct(productName));
    }

    // Endpoint for Stockist role: Salt composition market exploration, not just product exploration, so it includes comparison between brands, drug strength, form, and total stock available
    @GetMapping("/salt-exploration")
    public ResponseEntity<List<GenericSaltExplorationProjection>> exploreProductsBySaltComposition() {
        return ResponseEntity.ok(catalogService.exploreProductsBySaltComposition());
    }

    // Endpoint for Stockist role: Brand comparison for clicked salt formulation (when a form and strength is selected for purchase-exploration, different brands will be compared with prices and stock availability)
    @GetMapping("/brand-comparison")
    public ResponseEntity<List<BrandComparisonProjection>> compareBrands(
            @RequestParam("saltComposition") String saltComposition,
            @RequestParam("drugStrength") Short drugStrength,
            @RequestParam("dosageForm") String dosageForm) {
        return ResponseEntity.ok(catalogService.compareBrandsForFormulation(saltComposition, drugStrength, dosageForm));
    }

    // Endpoint for Checkout Verification: Dynamic stock check
    @GetMapping("/{productId}/available-stock")//this endpoint will be used by two roles: Stockist & Brand
    public ResponseEntity<Map<String, Object>> getAvailableStock(@PathVariable("productId") String productId) {
        Long availableStock = catalogService.checkAvailableStock(productId);
        return ResponseEntity.ok(Map.of(
                "productId", productId,
                "availableQuantity", availableStock
        ));
    }

    //Add/Update Brand Products
    @PostMapping("/brand/offers")
    public ResponseEntity<BProductDetails> addOrUpdateBrandOffer(@RequestBody BProductDetails bProduct) {
        BProductDetails savedProduct = catalogService.saveOrUpdateBrandProduct(bProduct);
        return ResponseEntity.status(HttpStatus.CREATED).body(savedProduct);
    }

    //Add/Update Manufacturer Products
    @PostMapping("/manufacturer/offers")
    public ResponseEntity<MProductDetails> addOrUpdateManufacturerOffer(@RequestBody MProductDetails mProduct) {
        MProductDetails savedProduct = catalogService.saveOrUpdateManufacturerProduct(mProduct);
        return ResponseEntity.status(HttpStatus.CREATED).body(savedProduct);
    }

}