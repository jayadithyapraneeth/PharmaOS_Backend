package com.springboot.pharmaos.pharmaos_backend.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import org.hibernate.annotations.Immutable;

@Entity
@Immutable
@Table(name = "dynamic_stock_records")
public class DynamicStockRecordView {
    @Id
    @Column(name = "productid", length = 50)
    private String productid;

    @Column(name = "productname")
    private String productname;

    @Column(name = "productsource")
    private String productsource;

    @Column(name = "aggregatequantity")
    private Long aggregatequantity;

    public DynamicStockRecordView() {}

    // Getters only (since views are read-only)
    public String getProductid() { return productid; }
    public String getProductname() { return productname; }
    public String getProductsource() { return productsource; }
    public Long getAggregatequantity() { return aggregatequantity; }
}
