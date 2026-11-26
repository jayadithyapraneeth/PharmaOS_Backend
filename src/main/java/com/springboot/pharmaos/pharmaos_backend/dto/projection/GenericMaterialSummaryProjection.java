package com.springboot.pharmaos.pharmaos_backend.dto.projection;

public interface GenericMaterialSummaryProjection {
    String getGenericMaterial();
    Long getTotalBulkAvailable();
    Long getCompetingFactories();//returns number of manufacturers/factories supplying the specific composition found by the generic medicine name given by the government
}
