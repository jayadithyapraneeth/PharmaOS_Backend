package com.springboot.pharmaos.pharmaos_backend.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;

@Entity
@Table(name = "mproductdetails")
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler", "passwordHash"})
public class MProductDetails {

    @EmbeddedId
    private MProductDetailsId id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "manufacturerid", insertable = false, updatable = false)
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler", "passwordHash"})
    private UserDetails manufacturer;

    @Column(name = "productname", nullable = false, length = 100)
    private String productname;

    @Column(name = "casnumber", nullable = false, length = 20)
    private String casnumber;

    @Column(name = "drugstrength", nullable = false, length = 50)
    private String drugstrength;

    @Column(name = "dosageform", nullable = false, length = 50)
    private String dosageform;

    @Column(name = "chemicalgrade", nullable = false, length = 20)
    private String chemicalgrade;

    @Column(name = "puritypercentage", nullable = false, precision = 5, scale = 2)
    private BigDecimal puritypercentage;

    @Column(name = "unitprice", nullable = false, precision = 12, scale = 2)
    private BigDecimal unitprice;

    @Column(name = "minorderquantity", nullable = false)
    private Integer minorderquantity = 1;

    @Column(name = "availablequantity", nullable = false)
    private Integer availablequantity = 0;

    @Column(name = "availabilitystatus", nullable = false)
    private Boolean availabilitystatus = true;

    @Column(name = "leadtimedays", nullable = false)
    private Integer leadtimedays = 7;

    @JdbcTypeCode(SqlTypes.ARRAY)
    @Column(name = "regulatorycertificates", columnDefinition = "varchar(50)[]")
    private List<String> regulatorycertificates;

    @Column(name = "createdat", insertable = false, updatable = false)
    private OffsetDateTime createdat;

    @Column(name = "updatedat", insertable = false, updatable = false)
    private OffsetDateTime updatedat;

    public MProductDetails() {}

    public MProductDetailsId getId() {
        return id;
    }

    public void setId(MProductDetailsId id) {
        this.id = id;
    }

    public UserDetails getManufacturer() {
        return manufacturer;
    }

    public void setManufacturer(UserDetails manufacturer) {
        this.manufacturer = manufacturer;
    }

    public String getProductname() {
        return productname;
    }

    public void setProductname(String productname) {
        this.productname = productname;
    }

    public String getCasnumber() {
        return casnumber;
    }

    public void setCasnumber(String casnumber) {
        this.casnumber = casnumber;
    }

    public String getDrugstrength() {
        return drugstrength;
    }

    public void setDrugstrength(String drugstrength) {
        this.drugstrength = drugstrength;
    }

    public String getDosageform() {
        return dosageform;
    }

    public void setDosageform(String dosageform) {
        this.dosageform = dosageform;
    }

    public String getChemicalgrade() {
        return chemicalgrade;
    }

    public void setChemicalgrade(String chemicalgrade) {
        this.chemicalgrade = chemicalgrade;
    }

    public BigDecimal getPuritypercentage() {
        return puritypercentage;
    }

    public void setPuritypercentage(BigDecimal puritypercentage) {
        this.puritypercentage = puritypercentage;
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

    public Integer getAvailablequantity() {
        return availablequantity;
    }

    public void setAvailablequantity(Integer availablequantity) {
        this.availablequantity = availablequantity;
    }

    public Boolean getAvailabilitystatus() {
        return availabilitystatus;
    }

    public void setAvailabilitystatus(Boolean availabilitystatus) {
        this.availabilitystatus = availabilitystatus;
    }

    public Integer getLeadtimedays() {
        return leadtimedays;
    }

    public void setLeadtimedays(Integer leadtimedays) {
        this.leadtimedays = leadtimedays;
    }

    public List<String> getRegulatorycertificates() {
        return regulatorycertificates;
    }

    public void setRegulatorycertificates(List<String> regulatorycertificates) {
        this.regulatorycertificates = regulatorycertificates;
    }

    public OffsetDateTime getCreatedat() {
        return createdat;
    }

    public OffsetDateTime getUpdatedat() {
        return updatedat;
    }

}
