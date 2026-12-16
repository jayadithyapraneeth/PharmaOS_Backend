package com.springboot.pharmaos.pharmaos_backend.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.LocalDate;
import java.time.OffsetDateTime;

@Entity
@Table(name = "batchdetails")
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler", "passwordHash"})
public class BatchDetails {
    @EmbeddedId
    private BatchDetailsId id;

    @Enumerated(EnumType.STRING)
    @Column(name = "supplierrole", nullable = false)
    @JdbcTypeCode(SqlTypes.NAMED_ENUM)
    private UserRole supplierrole;

    @Column(name = "expirydate", nullable = false)
    private LocalDate expirydate;

    @Column(name = "recordedquantity", nullable = false)
    private Integer recordedquantity = 0;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "manufacturerid")
    private UserDetails manufacturer;

    @Column(name = "createdat", insertable = false, updatable = false)
    private OffsetDateTime createdat;

    @Column(name = "updatedat", insertable = false, updatable = false)
    private OffsetDateTime updatedat;

    // Getters and Setters...
    public BatchDetailsId getId() { return id; }
    public void setId(BatchDetailsId id) { this.id = id; }

    public UserRole getSupplierrole() { return supplierrole; }
    public void setSupplierrole(UserRole supplierrole) { this.supplierrole = supplierrole; }

    public LocalDate getExpirydate() { return expirydate; }
    public void setExpirydate(LocalDate expirydate) { this.expirydate = expirydate; }

    public Integer getRecordedquantity() { return recordedquantity; }
    public void setRecordedquantity(Integer recordedquantity) { this.recordedquantity = recordedquantity; }

    public UserDetails getManufacturer() { return manufacturer; }
    public void setManufacturer(UserDetails manufacturer) { this.manufacturer = manufacturer; }

    public OffsetDateTime getCreatedat() {
        return createdat;
    }

    public void setCreatedat(OffsetDateTime createdat) {
        this.createdat = createdat;
    }

    public OffsetDateTime getUpdatedat() {
        return updatedat;
    }

    public void setUpdatedat(OffsetDateTime updatedat) {
        this.updatedat = updatedat;
    }
}
