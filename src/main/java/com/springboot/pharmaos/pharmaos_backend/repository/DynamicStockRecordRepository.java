package com.springboot.pharmaos.pharmaos_backend.repository;

import com.springboot.pharmaos.pharmaos_backend.entity.DynamicStockRecordView;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DynamicStockRecordRepository extends JpaRepository<DynamicStockRecordView, String> {
    List<DynamicStockRecordView> findByProductsource(String productsource);

    @Query("SELECT s FROM DynamicStockRecordView s WHERE s.aggregatequantity < :threshold")
    List<DynamicStockRecordView> findLowStockProducts(@Param("threshold") Long threshold);
}
