package com.springboot.pharmaos.pharmaos_backend.controller;

import com.springboot.pharmaos.pharmaos_backend.dto.BatchRequestDTO;
import com.springboot.pharmaos.pharmaos_backend.dto.BatchResponseDTO;
import com.springboot.pharmaos.pharmaos_backend.dto.InventorySummaryDTO;
import com.springboot.pharmaos.pharmaos_backend.service.InventoryService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/pharmaos1/inventory")
public class InventoryController {

    private final InventoryService inventoryService;

    public InventoryController(InventoryService inventoryService) {
        this.inventoryService = inventoryService;
    }

    // 1. Ingest / Add Batch Endpoint
    @PostMapping("/batches")
    public ResponseEntity<BatchResponseDTO> addBatch(
            Authentication authentication,
            @RequestBody BatchRequestDTO batchDTO) {
        String authenticatedUserId = (String) authentication.getPrincipal();
        BatchResponseDTO response = inventoryService.addBatch(authenticatedUserId, batchDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // 2. List Seller's Batches
    @GetMapping("/batches")
    public ResponseEntity<List<BatchResponseDTO>> getSellerBatches(Authentication authentication) {
        String authenticatedUserId = (String) authentication.getPrincipal();
        return ResponseEntity.ok(inventoryService.getSellerBatches(authenticatedUserId));
    }

    // 3. List Batches for Specific Product
    @GetMapping("/batches/{productId}")
    public ResponseEntity<List<BatchResponseDTO>> getBatchesForProduct(
            Authentication authentication,
            @PathVariable("productId") String productId) {
        String authenticatedUserId = (String) authentication.getPrincipal();
        return ResponseEntity.ok(inventoryService.getBatchesForProduct(authenticatedUserId, productId));
    }

    // 4. Remove Unreserved Batch Endpoint
    @DeleteMapping("/batches")
    public ResponseEntity<Void> removeBatch(
            Authentication authentication,
            @RequestParam("productId") String productId,
            @RequestParam("batchNumber") String batchNumber,
            @RequestParam(value = "unregisteredManufacturerName", required = false, defaultValue = "Primary_Source") String unregisteredManufacturerName) {
        String authenticatedUserId = (String) authentication.getPrincipal();
        inventoryService.removeBatch(authenticatedUserId, productId, batchNumber, unregisteredManufacturerName);
        return ResponseEntity.noContent().build();
    }

    // 5. Seller Inventory Breakdown Summary Endpoint
    @GetMapping("/summary")
    public ResponseEntity<List<InventorySummaryDTO>> getInventorySummary(Authentication authentication) {
        String authenticatedUserId = (String) authentication.getPrincipal();
        return ResponseEntity.ok(inventoryService.getSellerInventorySummary(authenticatedUserId));
    }
}
