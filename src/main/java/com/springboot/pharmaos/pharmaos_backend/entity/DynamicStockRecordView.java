package com.springboot.pharmaos.pharmaos_backend.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.Immutable;

import java.math.BigDecimal;

@Entity
@Immutable
@Table(name = "dynamic_stock_records")
public class DynamicStockRecordView {

    @EmbeddedId
    private DynamicStockRecordId id;

    @Column(name = "productname")
    private String productname;

    @Column(name = "unitprice", precision = 12, scale = 2)
    private BigDecimal unitprice;

    @Column(name = "minorderquantity")
    private Integer minorderquantity;

    @Column(name = "isavailable")
    private Boolean isavailable;

    @Column(name = "aggregatequantity")
    private Long aggregatequantity;

    public DynamicStockRecordView() {}

    public DynamicStockRecordId getId() {
        return id;
    }

//    public void setId(DynamicStockRecordId id) {
//        this.id = id;
//    }

    public String getProductname() {
        return productname;
    }

//    public void setProductname(String productname) {
//        this.productname = productname;
//    }

    public BigDecimal getUnitprice() {
        return unitprice;
    }

//    public void setUnitprice(BigDecimal unitprice) {
//        this.unitprice = unitprice;
//    }

    public Integer getMinorderquantity() {
        return minorderquantity;
    }

//    public void setMinorderquantity(Integer minorderquantity) {
//        this.minorderquantity = minorderquantity;
//    }

    public Boolean getIsavailable() {
        return isavailable;
    }

//    public void setIsavailable(Boolean isavailable) {
//        this.isavailable = isavailable;
//    }

    public Long getAggregatequantity() {
        return aggregatequantity;
    }

//    public void setAggregatequantity(Long aggregatequantity) {
//        this.aggregatequantity = aggregatequantity;
//    }
}
