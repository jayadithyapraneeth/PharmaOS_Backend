package com.springboot.pharmaos.pharmaos_backend.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.annotations.Type;
import org.hibernate.type.SqlTypes;

import java.time.OffsetDateTime;
import java.util.List;

@Entity
@Table(name = "returnedorders")
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class ReturnedOrders {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "return_order_id")
    private Long returnOrderId;

    @Column(name = "order_id", nullable = false, length = 50)
    private String orderId;

    @Column(name = "seller_id", nullable = false, length = 50)
    private String sellerId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumns({  @JoinColumn( name = "order_id",
                    referencedColumnName = "order_id",
                    insertable = false,
                    updatable = false),
                    @JoinColumn( name = "seller_id",
                    referencedColumnName = "seller_id",
                    insertable = false,
                    updatable = false)}
    )
    @JsonIgnore
    private OrderHistory order;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "buyer_id", nullable = false)
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler", "passwordHash"})
    private UserDetails buyer;

    @Type(OrderItemStructureArrayType.class)
    @Column(name = "returneditems", nullable = false, columnDefinition = "orderitemstructure[]")
    private List<OrderItemStructure> returneditems;

    @Column(name = "reason", nullable = false, columnDefinition = "text")
    private String reason;

    @Enumerated(EnumType.STRING)
    @Column(name = "status")
    @JdbcTypeCode(SqlTypes.NAMED_ENUM)
    private ReturnStatus status = ReturnStatus.PENDING;

    @Column(name = "createdat", insertable = false, updatable = false)
    private OffsetDateTime createdat;

    @Column(name = "updatedat", insertable = false, updatable = false)
    private OffsetDateTime updatedat;

    @Column(name = "is_received", nullable = false)
    private Boolean isReceived = false;

    @Column(name = "is_resellable", nullable = false)
    private Boolean isResellable = false;

    // Getters and Setters...
    public Long getReturnOrderId() { return returnOrderId; }
    public void setReturnOrderId(Long returnOrderId) { this.returnOrderId = returnOrderId; }

    public OrderHistory getOrder() { return order; }
    public void setOrder(OrderHistory order) { this.order = order; }

    public UserDetails getBuyer() { return buyer; }
    public void setBuyer(UserDetails buyer) { this.buyer = buyer; }

    public UserDetails getSeller() { return seller; }
    public void setSeller(UserDetails seller) { this.seller = seller; }

    public List<OrderItemStructure> getReturneditems() { return returneditems; }
    public void setReturneditems(List<OrderItemStructure> returneditems) { this.returneditems = returneditems; }

    public String getReason() { return reason; }
    public void setReason(String reason) { this.reason = reason; }

    public ReturnStatus getStatus() { return status; }
    public void setStatus(ReturnStatus status) { this.status = status; }

    public String getOrderId() {return orderId;}
    public void setOrderId(String orderId) {this.orderId = orderId;}

    public String getSellerId() {
        return sellerId;
    }public void setSellerId(String sellerId) {
        this.sellerId = sellerId;
    }

    public Boolean getReceived() {
        return isReceived;
    }public void setReceived(Boolean received) {
        isReceived = received;
    }

    public Boolean getResellable() {
        return isResellable;
    }public void setResellable(Boolean resellable) {
        isResellable = resellable;
    }

    public UserDetails getBuyer() {
        return buyer;
    }

    public void setBuyer(UserDetails buyer) {
        this.buyer = buyer;
    }

    public List<OrderItemStructure> getReturneditems() {
        return returneditems;
    }public void setReturneditems(List<OrderItemStructure> orderItemStructureList) {
        this.returneditems = orderItemStructureList;
    }
}
