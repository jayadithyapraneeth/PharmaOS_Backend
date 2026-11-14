package com.springboot.pharmaos.pharmaos_backend.dto.projection;

import java.math.BigDecimal;

public interface FactoryProductDetailProjection {
    String getProductId();
    String getFactoryCompanyName();
    BigDecimal getUnitPrice();
    Long getFactoryAvailableStock();
}
