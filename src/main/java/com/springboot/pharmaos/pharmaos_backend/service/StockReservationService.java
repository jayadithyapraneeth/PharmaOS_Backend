package com.springboot.pharmaos.pharmaos_backend.service;

import com.springboot.pharmaos.pharmaos_backend.entity.BatchDetails;
import com.springboot.pharmaos.pharmaos_backend.entity.StockReservation;
import com.springboot.pharmaos.pharmaos_backend.entity.UserRole;
import com.springboot.pharmaos.pharmaos_backend.repository.BatchDetailsRepository;
import com.springboot.pharmaos.pharmaos_backend.repository.StockReservationRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
@Transactional
public class StockReservationService {

    private final BatchDetailsRepository batchRepository;
    private final StockReservationRepository reservationRepository;

    public StockReservationService(BatchDetailsRepository batchRepository, StockReservationRepository reservationRepository) {
        this.batchRepository = batchRepository;
        this.reservationRepository = reservationRepository;
    }

    public List<StockReservation> reserveStockFEFO(String orderId, String sellerId, UserRole sellerRole, String productId, int requestedQuantity) {

        // 1. Lock physical batch rows in FEFO order (PESSIMISTIC_WRITE)
        List<BatchDetails> batches = batchRepository.findAvailableBatchesForFEFO(sellerId, productId, sellerRole);

        int remainingToReserve = requestedQuantity;
        List<StockReservation> reservations = new ArrayList<>();

        for (BatchDetails batch : batches) {
            if (remainingToReserve <= 0) break;

            int physicalQty = batch.getRecordedquantity();
            if (physicalQty <= 0) continue;

            // Extract composite batch identity attributes
            String supplierId = batch.getId().getSupplierid();
            String pId = batch.getId().getProductid();
            String batchNum = batch.getId().getBatchnumber();
            String unregMfg = (batch.getId().getUnregisteredmanufacturername() != null &&
                    !batch.getId().getUnregisteredmanufacturername().isBlank())
                    ? batch.getId().getUnregisteredmanufacturername() : "Primary_Source";

            // 2. Query active reserved quantity for exact batch identity
            Integer activeReserved = reservationRepository.sumActiveReservedQuantityForBatch(
                    supplierId, pId, batchNum, unregMfg
            );
            int activeReservedQty = activeReserved != null ? activeReserved : 0;

            // 3. Calculate Net Available Stock
            int netAvailable = physicalQty - activeReservedQty;
            if (netAvailable <= 0) continue;

            int allocateQty = Math.min(remainingToReserve, netAvailable);

            StockReservation res = new StockReservation();
            res.setOrderId(orderId);
            res.setSellerId(sellerId);
            res.setProductId(productId);
            res.setSupplierId(supplierId);
            res.setSupplierRole(batch.getSupplierrole());
            res.setBatchNumber(batchNum);
            res.setUnregisteredManufacturerName(unregMfg);
            res.setReservedQuantity(allocateQty);
            res.setStatus("ACTIVE");

            reservations.add(res);
            remainingToReserve -= allocateQty;
        }

        // 4. All-or-nothing failure guard
        if (remainingToReserve > 0) {
            throw new IllegalStateException("Insufficient available stock to fulfill requested quantity for product: " + productId);
        }

        return reservationRepository.saveAll(reservations);
    }

    public void releaseReservationsForOrder(String orderId, String sellerId) {
//        StockReservation stockReservation = StockReservationRepository.findByOrderIdAndSellerIdAndStatus(orderId, sellerId);
//        StockReservationRepository.deleteByID(stockReservation);
        List<StockReservation> activeReservations = StockReservationRepository.findByOrderIdAndSellerIdAndStatus(orderId, sellerId, "ACTIVE");

        for (StockReservation reservation : activeReservations) {
            reservation.setStatus("RELEASED");
        }
        reservationRepository.saveAll(activeReservations);
    }
}