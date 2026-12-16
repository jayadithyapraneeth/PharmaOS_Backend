package com.springboot.pharmaos.pharmaos_backend.entity;

import jakarta.persistence.Embeddable;

import java.util.Objects;

@Embeddable
public class BatchDetailsId {//this is a composite primary key

    private String supplierid;//it is the sellerid
    private String productid;
    private String batchnumber;
    private String unregisteredmanufacturername;

    public BatchDetailsId() {}

    public BatchDetailsId(String supplierid, String productid, String batchnumber, String unregisteredmanufacturername) {
        this.supplierid = supplierid;
        this.productid = productid;
        this.batchnumber = batchnumber;
        this.unregisteredmanufacturername = unregisteredmanufacturername;
    }

    // Getters, Setters, equals(), and hashCode()
    public String getSupplierid() { return supplierid; }
    public void setSupplierid(String supplierid) { this.supplierid = supplierid; }

    public String getProductid() { return productid; }
    public void setProductid(String productid) { this.productid = productid; }

    public String getBatchnumber() { return batchnumber; }
    public void setBatchnumber(String batchnumber) { this.batchnumber = batchnumber; }

    public String getUnregisteredmanufacturername() { return unregisteredmanufacturername; }
    public void setUnregisteredmanufacturername(String unregisteredmanufacturername) { this.unregisteredmanufacturername = unregisteredmanufacturername; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        BatchDetailsId that = (BatchDetailsId) o;
        return Objects.equals(supplierid, that.supplierid) &&
                Objects.equals(productid, that.productid) &&
                Objects.equals(batchnumber, that.batchnumber) &&
                Objects.equals(unregisteredmanufacturername, that.unregisteredmanufacturername);
    }

    @Override
    public int hashCode() {
        return Objects.hash(supplierid, productid, batchnumber, unregisteredmanufacturername);
    }
}
