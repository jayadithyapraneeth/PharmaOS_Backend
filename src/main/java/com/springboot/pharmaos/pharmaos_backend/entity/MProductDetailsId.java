package com.springboot.pharmaos.pharmaos_backend.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

import java.io.Serializable;
import java.util.Objects;

@Embeddable
public class MProductDetailsId implements Serializable {

    @Column(name = "manufacturerid", length = 50)
    private String manufacturerid;

    @Column(name = "productid", length = 50)
    private String productid;

    public MProductDetailsId() {}

    public MProductDetailsId(String manufacturerid, String productid) {
        this.manufacturerid = manufacturerid;
        this.productid = productid;
    }

    public String getManufacturerid() {
        return manufacturerid;
    }

    public void setManufacturerid(String manufacturerid) {
        this.manufacturerid = manufacturerid;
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
        MProductDetailsId that = (MProductDetailsId) o;
        return Objects.equals(manufacturerid, that.manufacturerid) && Objects.equals(productid, that.productid);
    }

    @Override
    public int hashCode() {
        return Objects.hash(manufacturerid, productid);
    }
}
