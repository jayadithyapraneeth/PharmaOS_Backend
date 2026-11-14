package com.springboot.pharmaos.pharmaos_backend.dto.projection;

import java.math.BigDecimal;

public interface BrandComparisonProjection {
    String getProductId();
    String getBrandName();
    String getManufacturingCompany();
    BigDecimal getUnitPrice();
    Integer getMinOrderQuantity();
    Long getBrandSpecificStock();
    String getSchemeDetails();
}
