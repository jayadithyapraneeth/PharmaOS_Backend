package com.springboot.pharmaos.pharmaos_backend.repository;

import com.springboot.pharmaos.pharmaos_backend.entity.StockReservation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface StockReservationRepository extends JpaRepository<StockReservation, Long> {
    static List<StockReservation> findByOrderIdAndSellerIdAndStatus(String orderId, String sellerId, String status) {
        return null;
    }

    @Query("""
        SELECT COALESCE(SUM(r.reservedQuantity), 0)
        FROM StockReservation r
        WHERE r.supplierId = :supplierId
          AND r.productId = :productId
          AND r.batchNumber = :batchNumber
          AND r.unregisteredManufacturerName = :unregisteredManufacturerName
          AND r.status = 'ACTIVE'
    """)
    Integer sumActiveReservedQuantityForBatch(
            @Param("supplierId") String supplierId,
            @Param("productId") String productId,
            @Param("batchNumber") String batchNumber,
            @Param("unregisteredManufacturerName") String unregisteredManufacturerName
    );

    boolean existsBySupplierIdAndProductIdAndBatchNumberAndUnregisteredManufacturerNameAndStatus(
            String supplierId, String productId, String batchNumber, String unregisteredManufacturerName, String status
    );
}
