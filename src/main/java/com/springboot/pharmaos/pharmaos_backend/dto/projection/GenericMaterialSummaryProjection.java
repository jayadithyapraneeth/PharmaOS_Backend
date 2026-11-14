package com.springboot.pharmaos.pharmaos_backend.dto.projection;

public interface GenericMaterialSummaryProjection {
    String getGenericMaterial();
    Long getTotalBulkAvailable();
    Long getCompetingFactories();
}
