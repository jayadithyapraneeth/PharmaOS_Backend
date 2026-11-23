package com.springboot.pharmaos.pharmaos_backend.repository;

import com.springboot.pharmaos.pharmaos_backend.dto.projection.BrandComparisonProjection;
import com.springboot.pharmaos.pharmaos_backend.dto.projection.FactoryProductDetailProjection;
import com.springboot.pharmaos.pharmaos_backend.dto.projection.GenericMaterialSummaryProjection;
import com.springboot.pharmaos.pharmaos_backend.dto.projection.GenericSaltExplorationProjection;
import com.springboot.pharmaos.pharmaos_backend.entity.DynamicStockRecordView;
import org.hibernate.internal.util.Optional;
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

    // Strategy 1 (Brand Exploration): Summary of generic materials offered by factories
    @Query(nativeQuery = true, value = """
        SELECT 
            LOWER(v.productname) AS genericMaterial,
            SUM(v.aggregatequantity) AS totalBulkAvailable,
            COUNT(DISTINCT m.manufacturerid) AS competingFactories
        FROM dynamic_stock_records v
        JOIN mproductdetails m ON v.productid = m.productid
        WHERE v.productsource = 'MANUFACTURER' 
          AND v.aggregatequantity > 0
        GROUP BY LOWER(v.productname)
        ORDER BY genericMaterial ASC
    """)
    List<GenericMaterialSummaryProjection> findGenericMaterialSummaries();

    // Strategy 2 (Brand Details): Factory offers for a specific generic product
    @Query(nativeQuery = true, value = """
        SELECT 
            v.productid AS productId,
            u.fullname AS factoryCompanyName,
            m.unitprice AS unitPrice,
            v.aggregatequantity AS factoryAvailableStock
        FROM dynamic_stock_records v
        JOIN mproductdetails m ON v.productid = m.productid
        JOIN userdetails u ON m.manufacturerid = u.userid
        WHERE LOWER(v.productname) = LOWER(:productName)
          AND v.aggregatequantity > 0
        ORDER BY m.unitprice ASC
    """)
    List<FactoryProductDetailProjection> findFactoryOffersForProduct(@Param("productName") String productName);

    // Strategy 3 (Distributor Exploration): Salt composition market exploration
    @Query(nativeQuery = true, value = """
        SELECT 
            INITCAP(b.saltcomposition) AS genericSalt,
            b.drugstrength AS drugStrength,
            b.dosageform AS dosageForm,
            COUNT(DISTINCT v.productid) AS totalAvailableBrands,
            MIN(b.unitprice) AS startingPrice,
            SUM(v.aggregatequantity) AS totalFormulationStock
        FROM dynamic_stock_records v
        JOIN bproductdetails b ON v.productid = b.productid
        WHERE v.productsource = 'BRAND' 
          AND v.aggregatequantity > 0
        GROUP BY LOWER(b.saltcomposition), b.saltcomposition, b.drugstrength, b.dosageform
        ORDER BY genericSalt ASC, b.drugstrength DESC
    """)
    List<GenericSaltExplorationProjection> exploreProductsBySaltComposition();

    // Strategy 4 (Distributor Comparison): Brand offers comparison for a specific salt formulation
    @Query(nativeQuery = true, value = """
        SELECT 
            v.productid AS productId,
            b.productname AS brandName,
            b.brandname AS manufacturingCompany,
            b.unitprice AS unitPrice,
            b.minorderquantity AS minOrderQuantity,
            v.aggregatequantity AS brandSpecificStock,
            b.schemedetails AS schemeDetails
        FROM dynamic_stock_records v
        JOIN bproductdetails b ON v.productid = b.productid
        WHERE LOWER(b.saltcomposition) = LOWER(:saltComposition)
          AND b.drugstrength = :drugStrength
          AND LOWER(b.dosageform) = LOWER(:dosageForm)
          AND v.productsource = 'BRAND'
          AND v.aggregatequantity > 0
        ORDER BY b.unitprice ASC
    """)
    List<BrandComparisonProjection> compareBrandsForFormulation(
            @Param("saltComposition") String saltComposition,
            @Param("drugStrength") Short drugStrength,
            @Param("dosageForm") String dosageForm
    );

    // Strategy 5 (Checkout Stock Check): Dynamic stock lookup for a single SKU
    @Query(nativeQuery = true, value = """
        SELECT aggregatequantity 
        FROM dynamic_stock_records 
        WHERE productid = :productId
    """)
    Optional<Long> findAvailableQuantityByProductId(@Param("productId") String productId);

}
