package com.springboot.pharmaos.pharmaos_backend.entity;

import jakarta.persistence.Embeddable;

import java.math.BigDecimal;

@Embeddable
public class OrderItemStructure {//it is a custom data type
    private String productid;
    private Integer quantity;
    private BigDecimal unitprice;

    public OrderItemStructure() {}

    public OrderItemStructure(String productid, Integer quantity, BigDecimal unitprice) {
        this.productid = productid;
        this.quantity = quantity;
        this.unitprice = unitprice;
    }

    // Getters and Setters
    public String getProductid() {
        return productid;
    } public void setProductid(String productid) {
        this.productid = productid;
    }

    public Integer getQuantity() {
        return quantity;
    } public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }

    public BigDecimal getUnitprice() {
        return unitprice;
    } public void setUnitprice(BigDecimal unitprice) {
        this.unitprice = unitprice;
    }
}
