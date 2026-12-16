package com.springboot.pharmaos.pharmaos_backend.repository;

import com.springboot.pharmaos.pharmaos_backend.dto.projection.BrandComparisonProjection;
import com.springboot.pharmaos.pharmaos_backend.dto.projection.FactoryProductDetailProjection;
import com.springboot.pharmaos.pharmaos_backend.dto.projection.GenericMaterialSummaryProjection;
import com.springboot.pharmaos.pharmaos_backend.dto.projection.GenericSaltExplorationProjection;
import com.springboot.pharmaos.pharmaos_backend.entity.DynamicStockRecordId;
import com.springboot.pharmaos.pharmaos_backend.entity.DynamicStockRecordView;

import java.math.BigDecimal;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DynamicStockRecordRepository extends JpaRepository<DynamicStockRecordView, DynamicStockRecordId> {

    @Query("SELECT v FROM DynamicStockRecordView v WHERE v.id.sellerId = :sellerId AND v.aggregatequantity <= v.minorderquantity")
    List<DynamicStockRecordView> findLowStockProductsForSeller(@Param("sellerId") String sellerId);

    // Strategy 1 (For Brands): Generic Material Bulk Availability
    @Query(nativeQuery = true, value = """
        SELECT 
            TRIM(m.casnumber) AS casNumber,
            INITCAP(MIN(TRIM(m.productname))) AS genericMaterial,
            UPPER(TRIM(m.chemicalgrade)) AS chemicalGrade,
            m.puritypercentage AS purityPercentage,
            INITCAP(TRIM(m.dosageform)) AS dosageForm,
            SUM(v.aggregatequantity) AS totalBulkAvailable,
            COUNT(DISTINCT v.seller_id) AS competingFactories,
            MIN(v.unitprice) AS startingUnitPrice
        FROM public.dynamic_stock_records v
        JOIN public.mproductdetails m 
          ON m.manufacturerid = v.seller_id AND m.productid = v.productid
        JOIN public.userdetails u 
          ON u.userid = v.seller_id
        WHERE v.productsource = 'MANUFACTURER' 
          AND v.isavailable = TRUE 
          AND v.aggregatequantity > 0
          AND u.accountstatus = 'ACTIVE'
        GROUP BY TRIM(m.casnumber), UPPER(TRIM(m.chemicalgrade)), m.puritypercentage, INITCAP(TRIM(m.dosageform))
        ORDER BY genericMaterial ASC, m.puritypercentage DESC
    """)
    List<GenericMaterialSummaryProjection> findGenericMaterialSummaries();

    // Strategy 2 (For Brands): Factory Offers for a Specific Generic Product Name
    @Query(nativeQuery = true, value = """
        SELECT 
            v.seller_id AS manufacturerId,
            u.fullname AS factoryCompanyName,
            v.productid AS productId,
            v.productname AS productName,
            m.drugstrength AS drugStrength,
            v.unitprice AS unitPrice,
            v.minorderquantity AS minOrderQuantity,
            m.leadtimedays AS leadTimeDays,
            v.aggregatequantity AS factoryAvailableStock
        FROM public.dynamic_stock_records v
        JOIN public.mproductdetails m 
          ON m.manufacturerid = v.seller_id AND m.productid = v.productid
        JOIN public.userdetails u 
          ON u.userid = v.seller_id
        WHERE v.productsource = 'MANUFACTURER' 
          AND v.isavailable = TRUE 
          AND v.aggregatequantity > 0
          AND u.accountstatus = 'ACTIVE'
          AND LOWER(TRIM(m.productname)) = LOWER(TRIM(:productName))
        ORDER BY v.unitprice ASC, m.leadtimedays ASC
    """)
    List<FactoryProductDetailProjection> findFactoryOffersForProduct(@Param("productName") String productName);

    // Strategy 2 (Alternative): Factory Offers by Specification Filters
//    @Query(nativeQuery = true, value = """
//        SELECT
//            v.seller_id AS manufacturerId,
//            u.fullname AS factoryCompanyName,
//            v.productid AS productId,
//            v.productname AS productName,
//            m.drugstrength AS drugStrength,
//            v.unitprice AS unitPrice,
//            v.minorderquantity AS minOrderQuantity,
//            m.leadtimedays AS leadTimeDays,
//            v.aggregatequantity AS factoryAvailableStock
//        FROM public.dynamic_stock_records v
//        JOIN public.mproductdetails m
//          ON m.manufacturerid = v.seller_id AND m.productid = v.productid
//        JOIN public.userdetails u
//          ON u.userid = v.seller_id
//        WHERE v.productsource = 'MANUFACTURER'
//          AND v.isavailable = TRUE
//          AND v.aggregatequantity > 0
//          AND u.accountstatus = 'ACTIVE'
//          AND TRIM(m.casnumber) = TRIM(:casNumber)
//          AND UPPER(TRIM(m.chemicalgrade)) = UPPER(TRIM(:chemicalGrade))
//          AND m.puritypercentage = :purityPercentage
//          AND LOWER(TRIM(m.dosageform)) = LOWER(TRIM(:dosageForm))
//        ORDER BY v.unitprice ASC, m.leadtimedays ASC
//    """)
//    List<FactoryProductDetailProjection> findFactoryOffersBySpec(
//            @Param("casNumber") String casNumber,
//            @Param("chemicalGrade") String chemicalGrade,
//            @Param("purityPercentage") BigDecimal purityPercentage,
//            @Param("dosageForm") String dosageForm
//    );

    @Query(value = """
        SELECT 
            m.manufacturerid AS manufacturerId,
            u.organization_name AS factoryCompanyName,
            m.productid AS productId,
            m.productname AS productName,
            m.drugstrength AS drugStrength,
            m.unitprice AS unitPrice,
            m.minorderquantity AS minOrderQuantity,
            m.leadtimedays AS leadTimeDays,
            v.aggregatequantity AS factoryAvailableStock
        FROM public.mproductdetails m
        JOIN public.userdetails u ON u.userid = m.manufacturerid
        JOIN public.dynamic_stock_records v 
          ON v.seller_id = m.manufacturerid 
         AND v.productid = m.productid 
         AND v.productsource = 'MANUFACTURER'
        WHERE v.isavailable = TRUE 
          AND v.aggregatequantity > 0
          AND u.accountstatus = 'ACTIVE'
          AND (:casNumber IS NULL OR TRIM(:casNumber) = '' OR TRIM(m.casnumber) = TRIM(:casNumber))
          AND (:chemicalGrade IS NULL OR TRIM(:chemicalGrade) = '' OR UPPER(TRIM(m.chemicalgrade)) = UPPER(TRIM(:chemicalGrade)))
          AND (:purityPercentage IS NULL OR m.puritypercentage >= :purityPercentage)
          AND (:dosageForm IS NULL OR TRIM(:dosageForm) = '' OR LOWER(TRIM(m.dosageform)) = LOWER(TRIM(:dosageForm)))
        ORDER BY m.unitprice ASC
    """, nativeQuery = true)
    List<FactoryProductDetailProjection> findFactoryOffersBySpec(
            @Param("casNumber") String casNumber,
            @Param("chemicalGrade") String chemicalGrade,
            @Param("purityPercentage") BigDecimal purityPercentage,
            @Param("dosageForm") String dosageForm
    );

    // Strategy 3 (For Distributors): Salt Composition Market Exploration
    @Query(nativeQuery = true, value = """
        SELECT 
            INITCAP(TRIM(b.saltcomposition)) AS genericSalt,
            b.drugstrength AS drugStrength,
            INITCAP(TRIM(b.dosageform)) AS dosageForm,
            COUNT(DISTINCT (v.seller_id, v.productid)) AS totalAvailableBrands,
            MIN(v.unitprice) AS startingPrice,
            SUM(v.aggregatequantity) AS totalFormulationStock
        FROM public.dynamic_stock_records v
        JOIN public.bproductdetails b 
          ON b.brandid = v.seller_id AND b.productid = v.productid
        JOIN public.userdetails u 
          ON u.userid = v.seller_id
        WHERE v.productsource = 'BRAND' 
          AND v.isavailable = TRUE 
          AND v.aggregatequantity > 0
          AND u.accountstatus = 'ACTIVE'
        GROUP BY INITCAP(TRIM(b.saltcomposition)), b.saltcomposition, b.drugstrength, INITCAP(TRIM(b.dosageform))
        ORDER BY genericSalt ASC, b.drugstrength DESC
    """)
    List<GenericSaltExplorationProjection> exploreProductsBySaltComposition();

    // Strategy 4 (For Distributors): Brand Deal Comparison for Selected Salt Formulation
    @Query(nativeQuery = true, value = """
        SELECT 
            v.seller_id AS brandId,
            v.productid AS productId,
            b.productname AS brandProductName,
            b.brandname AS manufacturingCompany,
            b.productlogourl AS productLogoUrl,
            b.therapeuticcategory AS therapeuticCategory,
            v.unitprice AS unitPrice,
            v.minorderquantity AS minOrderQuantity,
            b.schemedetails AS schemeDetails,
            v.aggregatequantity AS brandSpecificStock
        FROM public.dynamic_stock_records v
        JOIN public.bproductdetails b 
          ON b.brandid = v.seller_id AND b.productid = v.productid
        JOIN public.userdetails u 
          ON u.userid = v.seller_id
        WHERE v.productsource = 'BRAND' 
          AND v.isavailable = TRUE 
          AND v.aggregatequantity > 0
          AND u.accountstatus = 'ACTIVE'
          AND LOWER(TRIM(b.saltcomposition)) = LOWER(TRIM(:saltComposition))
          AND b.drugstrength = :drugStrength
          AND LOWER(TRIM(b.dosageform)) = LOWER(TRIM(:dosageForm))
        ORDER BY v.unitprice ASC
    """)
    List<BrandComparisonProjection> compareBrandsForFormulation(
            @Param("saltComposition") String saltComposition,
            @Param("drugStrength") Short drugStrength,
            @Param("dosageForm") String dosageForm
    );

    // Strategy 5 (Dynamic Stock Check): By Seller & Product ID
    @Query(nativeQuery = true, value = """
        SELECT aggregatequantity 
        FROM public.dynamic_stock_records 
        WHERE seller_id = :sellerId AND productid = :productId
    """)
    Optional<Long> findAvailableQuantityBySellerAndProductId(@Param("sellerId") String sellerId, @Param("productId") String productId);

    // Strategy 5 (Fallback): Global SKU lookup
    @Query(nativeQuery = true, value = """
        SELECT COALESCE(SUM(aggregatequantity), 0) 
        FROM public.dynamic_stock_records 
        WHERE productid = :productId
    """)
    Optional<Long> findAvailableQuantityByProductId(@Param("productId") String productId);
}
