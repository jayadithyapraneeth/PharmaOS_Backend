package com.springboot.pharmaos.pharmaos_backend.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.annotations.Type;
import org.hibernate.type.SqlTypes;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;

@Entity
@Table(name = "orderhistory")
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class OrderHistory {

    @EmbeddedId
    private OrderHistoryId id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "buyer_id", nullable = false)
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler", "passwordHash"})
    private UserDetails buyer;

    //Foreign key relationships to Checkout and Seller entities
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "order_id", insertable = false, updatable = false)
    @JsonIgnore
    private Checkout checkout;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "seller_id", insertable = false, updatable = false)
    @JsonIgnore
    private UserDetails seller;

    @Column(name = "buyer_organization_name", length = 255)
    private String buyerOrganizationName;

    @Column(name = "buyer_contact_person_name", length = 255)
    private String buyerContactPersonName;

    @Column(name = "buyer_contact_person_phone", length = 50)
    private String buyerContactPersonPhone;

    @Column(name = "date", insertable = false, updatable = false)
    private OffsetDateTime date;

    @Enumerated(EnumType.STRING)
    @Column(name = "status")
    @JdbcTypeCode(SqlTypes.NAMED_ENUM)
    private OrderStatus status = OrderStatus.PENDING;

//    @JdbcTypeCode(SqlTypes.ARRAY)
//    @Column(name = "orderitems",  nullable = false, columnDefinition = "orderitemstructure[]")
//    private List<OrderItemStructure> orderitems;

    @Type(OrderItemStructureArrayType.class)
    @Column(name = "orderitems", nullable = false, columnDefinition = "orderitemstructure[]")
    private List<OrderItemStructure> orderitems;

    @Enumerated(EnumType.STRING)
    @Column(name = "seller_role", nullable = false)
    @JdbcTypeCode(SqlTypes.NAMED_ENUM)
    private UserRole sellerrole;

    @Column(name = "updatedat", insertable = false, updatable = false)
    private OffsetDateTime updatedat;

    @Column(name = "subtotal_amount", nullable = false, precision = 12, scale = 2)
    private BigDecimal subtotalAmount = BigDecimal.ZERO;

    @Column(name = "logistics_cost", nullable = false, precision = 10, scale = 2)
    private BigDecimal logisticsCost = BigDecimal.ZERO;

    @Column(name = "delivery_address", columnDefinition = "text")
    private String deliveryAddress;

    @Column(name = "requested_delivery_date")
    private LocalDate requestedDeliveryDate;

    @Column(name = "estimated_delivery_date")
    private LocalDate estimatedDeliveryDate;

    @Column(name = "delivery_deducted", nullable = false)
    private Boolean deliveryDeducted = false;

    @Column(name = "delivered_at")
    private OffsetDateTime deliveredAt;


    // Getters and Setters...
    public OrderHistoryId getId() { return id; }
    public void setId(OrderHistoryId id) { this.id = id; }

    public UserDetails getBuyer() { return buyer; }
    public void setBuyer(UserDetails buyer) { this.buyer = buyer; }

    public OrderStatus getStatus() { return status; }
    public void setStatus(OrderStatus status) { this.status = status; }

    public List<OrderItemStructure> getOrderitems() { return orderitems; }
    public void setOrderitems(List<OrderItemStructure> orderitems) { this.orderitems = orderitems; }

    public UserRole getSellerrole() { return sellerrole; }
    public void setSellerrole(UserRole sellerrole) { this.sellerrole = sellerrole; }

    public OffsetDateTime getUpdatedat() {
        return updatedat;
    }

    public BigDecimal getLogisticsCost() {
        return logisticsCost;
    }public void setLogisticsCost(BigDecimal logisticsCost) {
        this.logisticsCost = logisticsCost;
    }

    public String getDeliveryAddress() {
        return deliveryAddress;
    }public void setDeliveryAddress(String deliveryAddress) {
        this.deliveryAddress = deliveryAddress;
    }

    public LocalDate getRequestedDeliveryDate() {
        return requestedDeliveryDate;
    }public void setRequestedDeliveryDate(LocalDate requestedDeliveryDate) {
        this.requestedDeliveryDate = requestedDeliveryDate;
    }

    public LocalDate getEstimatedDeliveryDate() {
        return estimatedDeliveryDate;
    }public void setEstimatedDeliveryDate(LocalDate estimatedDeliveryDate) {
        this.estimatedDeliveryDate = estimatedDeliveryDate;
    }

    public Boolean getDeliveryDeducted() {
        return deliveryDeducted;
    }public OffsetDateTime getDeliveredAt() {
        return deliveredAt;
    }

    public OffsetDateTime getDate() {
        return date;
    }

    public void setDate(OffsetDateTime date) {
        this.date = date;
    }

    public void setUpdatedat(OffsetDateTime updatedat) {
        this.updatedat = updatedat;
    }

    public void setDeliveredAt(OffsetDateTime deliveredAt) {
        this.deliveredAt = deliveredAt;
    }

    public UserDetails getSeller() {
        return seller;
    }

    public void setSeller(UserDetails seller) {
        this.seller = seller;
    }

    public Checkout getCheckout() {
        return checkout;
    }

    public void setCheckout(Checkout checkout) {
        this.checkout = checkout;
    }
    public BigDecimal getSubtotalAmount() {
        return subtotalAmount;
    }public void setSubtotalAmount(BigDecimal subtotalAmount) {
        this.subtotalAmount = subtotalAmount;
    }

    public String getBuyerOrganizationName() {
        return buyerOrganizationName;
    }

    public void setBuyerOrganizationName(String buyerOrganizationName) {
        this.buyerOrganizationName = buyerOrganizationName;
    }

    public String getBuyerContactPersonName() {
        return buyerContactPersonName;
    }

    public void setBuyerContactPersonName(String buyerContactPersonName) {
        this.buyerContactPersonName = buyerContactPersonName;
    }

    public String getBuyerContactPersonPhone() {
        return buyerContactPersonPhone;
    }

    public void setBuyerContactPersonPhone(String buyerContactPersonPhone) {
        this.buyerContactPersonPhone = buyerContactPersonPhone;
    }
}
