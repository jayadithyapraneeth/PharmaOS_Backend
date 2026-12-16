package com.springboot.pharmaos.pharmaos_backend.dto.projection;

import java.math.BigDecimal;

public interface GenericSaltExplorationProjection {

    String getGenericSalt();
    Short getDrugStrength();
    String getDosageForm();
    Long getTotalAvailableBrands();
    BigDecimal getStartingPrice();
    Long getTotalFormulationStock();

}
