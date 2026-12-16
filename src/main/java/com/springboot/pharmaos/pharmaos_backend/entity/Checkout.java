package com.springboot.pharmaos.pharmaos_backend.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
        import java.math.BigDecimal;
import java.time.OffsetDateTime;

@Entity
@Table(name = "checkout")
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler", "passwordHash"})
public class Checkout {
    @Id
    @Column(name = "order_id", length = 50)
    private String orderId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "buyer_id", nullable = false)
    private UserDetails buyer;

    @Column(name = "total_checkout_amount", nullable = false, precision = 12, scale = 2)
    private BigDecimal totalCheckoutAmount = BigDecimal.ZERO;

    @Column(name = "created_at", insertable = false, updatable = false)
    private OffsetDateTime createdAt;

    @Column(name = "updated_at", insertable = false, updatable = false)
    private OffsetDateTime updatedAt;



    public String getOrderId() {
        return orderId;
    }

    public void setOrderId(String orderId) {
        this.orderId = orderId;
    }

    public UserDetails getBuyer() {
        return buyer;
    }

    public void setBuyer(UserDetails buyer) {
        this.buyer = buyer;
    }

    public BigDecimal getTotalCheckoutAmount() {
        return totalCheckoutAmount;
    }

    public void setTotalCheckoutAmount(BigDecimal totalCheckoutAmount) {
        this.totalCheckoutAmount = totalCheckoutAmount;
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