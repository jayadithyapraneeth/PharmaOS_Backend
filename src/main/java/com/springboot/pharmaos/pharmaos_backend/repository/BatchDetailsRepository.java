package com.springboot.pharmaos.pharmaos_backend.repository;

import com.springboot.pharmaos.pharmaos_backend.entity.BatchDetails;
import com.springboot.pharmaos.pharmaos_backend.entity.BatchDetailsId;
import com.springboot.pharmaos.pharmaos_backend.entity.UserRole;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BatchDetailsRepository extends JpaRepository<BatchDetails, BatchDetailsId> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT b FROM BatchDetails b WHERE b.id.supplierid = :sellerId AND b.id.productid = :productId AND b.supplierrole = :sellerRole AND b.expirydate > CURRENT_DATE AND b.recordedquantity > 0 ORDER BY b.expirydate ASC, b.id.batchnumber ASC")
    List<BatchDetails> findAvailableBatchesForFEFO(
            @Param("sellerId") String sellerId,
            @Param("productId") String productId,
            @Param("sellerRole") UserRole sellerRole
    );

    List<BatchDetails> findByIdSupplieridAndSupplierrole(String supplierId, UserRole supplierRole);

    List<BatchDetails> findByIdSupplieridAndIdProductid(String supplierId, String productId);

    @Query("SELECT COALESCE(SUM(b.recordedquantity), 0) FROM BatchDetails b WHERE b.id.supplierid = :supplierId AND b.id.productid = :productId")
    Long sumRecordedQuantityBySupplierAndProduct(@Param("supplierId") String supplierId, @Param("productId") String productId);

}
