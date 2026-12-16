package com.springboot.pharmaos.pharmaos_backend.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

import java.io.Serializable;
import java.util.Objects;

@Embeddable
public class BProductDetailsId implements Serializable {

    @Column(name = "brandid", length = 50)
    private String brandid;

    @Column(name = "productid", length = 50)
    private String productid;

    public BProductDetailsId() {}

    public BProductDetailsId(String brandid, String productid) {
        this.brandid = brandid;
        this.productid = productid;
    }

    public String getBrandid() {
        return brandid;
    }

    public void setBrandid(String brandid) {
        this.brandid = brandid;
    }

    public String getProductid() {
        return productid;
    }

    public void setProductid(String productid) {
        this.productid = productid;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        BProductDetailsId that = (BProductDetailsId) o;
        return Objects.equals(brandid, that.brandid) && Objects.equals(productid, that.productid);
    }

    @Override
    public int hashCode() {
        return Objects.hash(brandid, productid);
    }
}
