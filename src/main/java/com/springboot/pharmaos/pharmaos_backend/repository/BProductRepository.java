package com.springboot.pharmaos.pharmaos_backend.repository;

import com.springboot.pharmaos.pharmaos_backend.entity.BProductDetails;
import com.springboot.pharmaos.pharmaos_backend.entity.BProductDetailsId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BProductRepository extends JpaRepository<BProductDetails, BProductDetailsId> {

    List<BProductDetails> findBySaltcompositionContainingIgnoreCase(String salt);

    List<BProductDetails> findByBrandnameContainingIgnoreCase(String brand);

    List<BProductDetails> findByIdBrandid(String brandId);

    @Query("SELECT b FROM BProductDetails b WHERE b.isavailable = true AND b.availablequantity >= :minQty")
    List<BProductDetails> findAvailableProductsWithMinStock(@Param("minQty") Integer minQty);
}
