package com.springboot.pharmaos.pharmaos_backend.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

@Entity
@Table(name = "bproductdetails")
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler", "passwordHash"})
public class BProductDetails {

    @EmbeddedId
    private BProductDetailsId id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "brandid", insertable = false, updatable = false)
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler", "passwordHash"})
    private UserDetails brand;

    @Column(name = "productname", nullable = false, length = 50)
    private String productname;

    @Column(name = "brandname", nullable = false, length = 100)
    private String brandname;

    @Column(name = "saltcomposition", nullable = false, columnDefinition = "text")
    private String saltcomposition;

    @Column(name = "drugstrength", nullable = false)
    private Short drugstrength;

    @Column(name = "dosageform", nullable = false, length = 50)
    private String dosageform;

    @Column(name = "therapeuticcategory", length = 100)
    private String therapeuticcategory;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "manufacturerid")
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler", "passwordHash"})
    private UserDetails manufacturer;

    @Column(name = "unregistered_manufacturer_name", length = 50)
    private String unregistered_manufacturer_name;

    @Column(name = "productlogourl", columnDefinition = "text")
    private String productlogourl;

    @Column(name = "unitprice", nullable = false, precision = 10, scale = 2)
    private BigDecimal unitprice;

    @Column(name = "minorderquantity", nullable = false)
    private Integer minorderquantity = 1;

    @Column(name = "schemedetails", columnDefinition = "text")
    private String schemedetails;

    @Column(name = "availablequantity", nullable = false)
    private Integer availablequantity = 0;

    @Column(name = "isavailable", nullable = false)
    private Boolean isavailable = true;

    @Column(name = "createdat", insertable = false, updatable = false)
    private OffsetDateTime createdat;

    @Column(name = "updatedat", insertable = false, updatable = false)
    private OffsetDateTime updatedat;

    public BProductDetails() {}

    public BProductDetailsId getId() {
        return id;
    }

    public void setId(BProductDetailsId id) {
        this.id = id;
    }

    public UserDetails getBrand() {
        return brand;
    }

    public void setBrand(UserDetails brand) {
        this.brand = brand;
    }

    public String getProductname() {
        return productname;
    }

    public void setProductname(String productname) {
        this.productname = productname;
    }

    public String getBrandname() {
        return brandname;
    }

    public void setBrandname(String brandname) {
        this.brandname = brandname;
    }

    public String getSaltcomposition() {
        return saltcomposition;
    }

    public void setSaltcomposition(String saltcomposition) {
        this.saltcomposition = saltcomposition;
    }

    public Short getDrugstrength() {
        return drugstrength;
    }

    public void setDrugstrength(Short drugstrength) {
        this.drugstrength = drugstrength;
    }

    public String getDosageform() {
        return dosageform;
    }

    public void setDosageform(String dosageform) {
        this.dosageform = dosageform;
    }

    public String getTherapeuticcategory() {
        return therapeuticcategory;
    }

    public void setTherapeuticcategory(String therapeuticcategory) {
        this.therapeuticcategory = therapeuticcategory;
    }

    public UserDetails getManufacturer() {
        return manufacturer;
    }

    public void setManufacturer(UserDetails manufacturer) {
        this.manufacturer = manufacturer;
    }

    public String getProductlogourl() {
        return productlogourl;
    }

    public void setProductlogourl(String productlogourl) {
        this.productlogourl = productlogourl;
    }

    public BigDecimal getUnitprice() {
        return unitprice;
    }

    public void setUnitprice(BigDecimal unitprice) {
        this.unitprice = unitprice;
    }

    public Integer getMinorderquantity() {
        return minorderquantity;
    }

    public void setMinorderquantity(Integer minorderquantity) {
        this.minorderquantity = minorderquantity;
    }

    public String getSchemedetails() {
        return schemedetails;
    }

    public void setSchemedetails(String schemedetails) {
        this.schemedetails = schemedetails;
    }

    public Integer getAvailablequantity() {
        return availablequantity;
    }

    public void setAvailablequantity(Integer availablequantity) {
        this.availablequantity = availablequantity;
    }

    public Boolean getIsavailable() {
        return isavailable;
    }

    public void setIsavailable(Boolean isavailable) {
        this.isavailable = isavailable;
    }

    public OffsetDateTime getCreatedat() {
        return createdat;
    }

    public OffsetDateTime getUpdatedat() {
        return updatedat;
    }

    public String getUnregistered_manufacturer_name() {
        return unregistered_manufacturer_name;
    }

    public void setUnregistered_manufacturer_name(String unregistered_manufacturer_name) {
        this.unregistered_manufacturer_name = unregistered_manufacturer_name;
    }
}
