package com.springboot.pharmaos.pharmaos_backend.repository;

import com.springboot.pharmaos.pharmaos_backend.entity.BProductDetails;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BProductRepository extends JpaRepository<BProductDetails, String> {

    List<BProductDetails> findBySaltcompositionContainingIgnoreCase(String salt);

    List<BProductDetails> findByBrandnameContainingIgnoreCase(String brand);

    @Query("SELECT b FROM BProductDetails b WHERE b.isavailable = true AND b.availablequantity >= :minQty")
    List<BProductDetails> findAvailableProductsWithMinStock(@Param("minQty") Integer minQty);
}
