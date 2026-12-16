package com.springboot.pharmaos.pharmaos_backend.service;

import com.springboot.pharmaos.pharmaos_backend.dto.BatchRequestDTO;
import com.springboot.pharmaos.pharmaos_backend.dto.BatchResponseDTO;
import com.springboot.pharmaos.pharmaos_backend.dto.InventorySummaryDTO;
import com.springboot.pharmaos.pharmaos_backend.entity.*;
import com.springboot.pharmaos.pharmaos_backend.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Service
@Transactional
public class InventoryService {

    private final BatchDetailsRepository batchRepository;
    private final BProductRepository bProductRepository;
    private final MProductRepository mProductRepository;
    private final UserRepository userRepository;
    private final StockReservationRepository reservationRepository;
    private final DynamicStockRecordRepository stockViewRepository;

    public InventoryService(BatchDetailsRepository batchRepository,
                            BProductRepository bProductRepository,
                            MProductRepository mProductRepository,
                            UserRepository userRepository,
                            StockReservationRepository reservationRepository,
                            DynamicStockRecordRepository stockViewRepository) {
        this.batchRepository = batchRepository;
        this.bProductRepository = bProductRepository;
        this.mProductRepository = mProductRepository;
        this.userRepository = userRepository;
        this.reservationRepository = reservationRepository;
        this.stockViewRepository = stockViewRepository;
    }

    public BatchResponseDTO addBatch(String authenticatedUserId, BatchRequestDTO batchDTO) {
        UserDetails seller = userRepository.findById(authenticatedUserId)
                .orElseThrow(() -> new IllegalArgumentException("User account not found: " + authenticatedUserId));

        if (!"ACTIVE".equalsIgnoreCase(seller.getAccountstatus())) {
            throw new IllegalStateException("Account must be ACTIVE to manage inventory.");
        }

        if (seller.getRole() != UserRole.BRAND && seller.getRole() != UserRole.MANUFACTURER) {
            throw new IllegalArgumentException("Only BRAND and MANUFACTURER accounts can add inventory batches.");
        }

        if (batchDTO.productId() == null || batchDTO.productId().isBlank()) {
            throw new IllegalArgumentException("Product ID is required.");
        }

        if (batchDTO.batchNumber() == null || batchDTO.batchNumber().isBlank()) {
            throw new IllegalArgumentException("Batch number is required.");
        }

        if (batchDTO.expiryDate() == null || !batchDTO.expiryDate().isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("Expiry date must be in the future.");
        }

        if (batchDTO.recordedQuantity() == null || batchDTO.recordedQuantity() < 0) {
            throw new IllegalArgumentException("Recorded quantity must be zero or greater.");
        }

        // Validate product ownership under seller
        if (seller.getRole() == UserRole.BRAND) {
            BProductDetailsId bId = new BProductDetailsId(seller.getUserid(), batchDTO.productId());
            if (!bProductRepository.existsById(bId)) {
                throw new IllegalArgumentException("Product " + batchDTO.productId() + " is not registered under brand " + seller.getUserid());
            }
        } else {
            MProductDetailsId mId = new MProductDetailsId(seller.getUserid(), batchDTO.productId());
            if (!mProductRepository.existsById(mId)) {
                throw new IllegalArgumentException("Product " + batchDTO.productId() + " is not registered under manufacturer " + seller.getUserid());
            }
        }

        BatchDetailsId batchId = new BatchDetailsId(
                seller.getUserid(),
                batchDTO.productId(),
                batchDTO.batchNumber(),
                batchDTO.unregisteredManufacturerName()
        );

        BatchDetails batch = batchRepository.findById(batchId).orElseGet(BatchDetails::new);
        batch.setId(batchId);
        batch.setSupplierrole(seller.getRole());
        batch.setExpirydate(batchDTO.expiryDate());
        batch.setRecordedquantity(batchDTO.recordedQuantity());

        if (batchDTO.manufacturerId() != null && !batchDTO.manufacturerId().isBlank()) {
            UserDetails mfg = userRepository.findById(batchDTO.manufacturerId()).orElse(null);
            batch.setManufacturer(mfg);
        }

        BatchDetails saved = batchRepository.save(batch);

        return new BatchResponseDTO(
                saved.getId().getSupplierid(),
                saved.getSupplierrole(),
                saved.getId().getProductid(),
                saved.getId().getBatchnumber(),
                saved.getExpirydate(),
                saved.getRecordedquantity(),
                saved.getId().getUnregisteredmanufacturername(),
                saved.getManufacturer() != null ? saved.getManufacturer().getUserid() : null,
                saved.getCreatedat(),
                saved.getUpdatedat()
        );
    }

    @Transactional(readOnly = true)
    public List<BatchResponseDTO> getSellerBatches(String authenticatedUserId) {
        UserDetails seller = userRepository.findById(authenticatedUserId)
                .orElseThrow(() -> new IllegalArgumentException("User not found: " + authenticatedUserId));

        List<BatchDetails> batches = batchRepository.findByIdSupplieridAndSupplierrole(seller.getUserid(), seller.getRole());
        return batches.stream().map(b -> new BatchResponseDTO(
                b.getId().getSupplierid(),
                b.getSupplierrole(),
                b.getId().getProductid(),
                b.getId().getBatchnumber(),
                b.getExpirydate(),
                b.getRecordedquantity(),
                b.getId().getUnregisteredmanufacturername(),
                b.getManufacturer() != null ? b.getManufacturer().getUserid() : null,
                b.getCreatedat(),
                b.getUpdatedat()
        )).toList();
    }

    @Transactional(readOnly = true)
    public List<BatchResponseDTO> getBatchesForProduct(String authenticatedUserId, String productId) {
        List<BatchDetails> batches = batchRepository.findByIdSupplieridAndIdProductid(authenticatedUserId, productId);
        return batches.stream().map(b -> new BatchResponseDTO(
                b.getId().getSupplierid(),
                b.getSupplierrole(),
                b.getId().getProductid(),
                b.getId().getBatchnumber(),
                b.getExpirydate(),
                b.getRecordedquantity(),
                b.getId().getUnregisteredmanufacturername(),
                b.getManufacturer() != null ? b.getManufacturer().getUserid() : null,
                b.getCreatedat(),
                b.getUpdatedat()
        )).toList();
    }

    public void removeBatch(String authenticatedUserId, String productId, String batchNumber, String unregisteredManufacturerName) {
        String unreg = (unregisteredManufacturerName != null && !unregisteredManufacturerName.isBlank())
                ? unregisteredManufacturerName : "Primary_Source";

        BatchDetailsId batchId = new BatchDetailsId(authenticatedUserId, productId, batchNumber, unreg);
        BatchDetails batch = batchRepository.findById(batchId)
                .orElseThrow(() -> new IllegalArgumentException("Batch not found for deletion."));

        // Reservation Safety Check using exact batch composite identity
        boolean hasBatchReservations = reservationRepository
                .existsBySupplierIdAndProductIdAndBatchNumberAndUnregisteredManufacturerNameAndStatus(
                        authenticatedUserId, productId, batchNumber, unreg, "ACTIVE"
                );

        if (hasBatchReservations) {
            throw new IllegalStateException("Cannot remove batch " + batchNumber + ": active stock reservations depend on it.");
        }

        batchRepository.delete(batch);
    }


    @Transactional(readOnly = true)
    public List<InventorySummaryDTO> getSellerInventorySummary(String authenticatedUserId) {
        UserDetails seller = userRepository.findById(authenticatedUserId)
                .orElseThrow(() -> new IllegalArgumentException("User not found: " + authenticatedUserId));

        List<InventorySummaryDTO> summaries = new ArrayList<>();

        if (seller.getRole() == UserRole.BRAND) {
            List<BProductDetails> products = bProductRepository.findByIdBrandid(seller.getUserid());
            for (BProductDetails p : products) {
                Long physical = batchRepository.sumRecordedQuantityBySupplierAndProduct(seller.getUserid(), p.getId().getProductid());
                Long available = stockViewRepository.findAvailableQuantityByProductId(p.getId().getProductid()).orElse(0L);
                Long reserved = Math.max(0L, physical - available);

                summaries.add(new InventorySummaryDTO(p.getId().getProductid(), p.getProductname(), UserRole.BRAND, p.getUnitprice(), p.getMinorderquantity(), physical, reserved, available, p.getIsavailable()));
            }
        } else if (seller.getRole() == UserRole.MANUFACTURER) {
            List<MProductDetails> products = mProductRepository.findByIdManufacturerid(seller.getUserid());
            for (MProductDetails p : products) {
                Long physical = batchRepository.sumRecordedQuantityBySupplierAndProduct(seller.getUserid(), p.getId().getProductid());
                Long available = stockViewRepository.findAvailableQuantityByProductId(p.getId().getProductid()).orElse(0L);
                Long reserved = Math.max(0L, physical - available);

                summaries.add(new InventorySummaryDTO(p.getId().getProductid(), p.getProductname(), UserRole.MANUFACTURER, p.getUnitprice(), p.getMinorderquantity(), physical, reserved, available, p.getAvailabilitystatus()));
            }
        }

        return summaries;
    }
}
