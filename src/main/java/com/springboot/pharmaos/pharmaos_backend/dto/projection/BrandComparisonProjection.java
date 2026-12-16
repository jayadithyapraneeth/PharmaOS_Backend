package com.springboot.pharmaos.pharmaos_backend.dto.projection;

import java.math.BigDecimal;

public interface BrandComparisonProjection {

    String getBrandId();
    String getProductId();
    String getBrandProductName();
    String getManufacturingCompany();
    String getProductLogoUrl();
    String getTherapeuticCategory();
    BigDecimal getUnitPrice();
    Integer getMinOrderQuantity();
    String getSchemeDetails();
    Long getBrandSpecificStock();

}
