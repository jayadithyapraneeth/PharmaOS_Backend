package com.springboot.pharmaos.pharmaos_backend.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.springboot.pharmaos.pharmaos_backend.entity.UserRole;
import jakarta.persistence.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.OffsetDateTime;

@Entity
@Table(name = "stock_reservations")
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler", "passwordHash"})
public class StockReservation {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "reservation_id")
    private Long reservationId;

    @Column(name = "order_id", nullable = false, length = 50)
    private String orderId;

    @Column(name = "seller_id", nullable = false, length = 50)
    private String sellerId;

    @Column(name = "product_id", nullable = false, length = 50)
    private String productId;

    @Column(name = "supplier_id", nullable = false, length = 50)//it is the sellerId, manufacturerId or brandId
    private String supplierId;

    @Enumerated(EnumType.STRING)
    @Column(name = "supplier_role", nullable = false)//it is just the user role
    @JdbcTypeCode(SqlTypes.NAMED_ENUM)
    private UserRole supplierRole;

    @Column(name = "batch_number", nullable = false, length = 100)
    private String batchNumber;

    @Column(name = "unregistered_manufacturer_name", nullable = false, length = 150)
    private String unregisteredManufacturerName = "Primary_Source";

    @Column(name = "reserved_quantity", nullable = false)
    private Integer reservedQuantity;

    @Column(name = "status", nullable = false, length = 20)
    private String status = "ACTIVE"; // ACTIVE, FULFILLED, RELEASED

    @Column(name = "created_at", insertable = false, updatable = false)
    private OffsetDateTime createdAt;

    @Column(name = "updated_at", insertable = false, updatable = false)
    private OffsetDateTime updatedAt;

    public Long getReservationId() {
        return reservationId;
    }public void setReservationId(Long reservationId) {
        this.reservationId = reservationId;
    }

    public String getOrderId() {
        return orderId;
    }public void setOrderId(String orderId) {
        this.orderId = orderId;
    }

    public String getSellerId() {
        return sellerId;
    }public void setSellerId(String sellerId) {
        this.sellerId = sellerId;
    }

    public String getProductId() {
        return productId;
    }public void setProductId(String productId) {
        this.productId = productId;
    }

    public String getSupplierId() {
        return supplierId;
    }public void setSupplierId(String supplierId) {
        this.supplierId = supplierId;
    }

    public UserRole getSupplierRole() {
        return supplierRole;
    }public void setSupplierRole(UserRole supplierRole) {
        this.supplierRole = supplierRole;
    }

    public String getBatchNumber() {
        return batchNumber;
    }public void setBatchNumber(String batchNumber) {
        this.batchNumber = batchNumber;
    }

    public String getUnregisteredManufacturerName() {
        return unregisteredManufacturerName;
    }public void setUnregisteredManufacturerName(String unregisteredManufacturerName) {
        this.unregisteredManufacturerName = unregisteredManufacturerName;
    }

    public Integer getReservedQuantity() {
        return reservedQuantity;
    }public void setReservedQuantity(Integer reservedQuantity) {
        this.reservedQuantity = reservedQuantity;
    }

    public String getStatus() {
        return status;
    }public void setStatus(String status) {
        this.status = status;
    }

    public OffsetDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(OffsetDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public OffsetDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(OffsetDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
}
