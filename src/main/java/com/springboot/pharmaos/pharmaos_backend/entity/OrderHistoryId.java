package com.springboot.pharmaos.pharmaos_backend.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import java.io.Serializable;
import java.util.Objects;

@Embeddable
public class OrderHistoryId implements Serializable {
    @Column(name = "order_id", length = 50)
    private String orderId;

    @Column(name = "seller_id", length = 50)
    private String sellerId;

    public OrderHistoryId() {}
    public OrderHistoryId(String orderId, String sellerId) {
        this.orderId = orderId;
        this.sellerId = sellerId;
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

    @Override
    public int hashCode() {
        return Objects.hash(orderId, sellerId);
    }

    @Override
    public boolean equals(Object o){
        OrderHistoryId givenId = (OrderHistoryId) o;
        return givenId.orderId.equals(this.orderId) && givenId.sellerId.equals(this.sellerId);
    }

    // equals(), and hashCode()...
}