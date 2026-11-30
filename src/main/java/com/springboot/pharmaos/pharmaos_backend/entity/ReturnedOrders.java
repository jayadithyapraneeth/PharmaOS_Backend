package com.springboot.pharmaos.pharmaos_backend.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.OffsetDateTime;
import java.util.List;

@Entity
@Table(name = "returnedorders")
public class ReturnedOrders {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "return_order_id")
    private Integer returnOrderId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "orderid", nullable = false)
    private OrderHistory order;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "buyerid", nullable = false)
    private UserDetails buyer;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "sellerid", nullable = false)
    private UserDetails seller;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "returneditems", nullable = false, columnDefinition = "jsonb")
    private List<OrderItemStructure> returneditems;

    @Column(name = "reason", nullable = false, columnDefinition = "text")
    private String reason;

    @Enumerated(EnumType.STRING)
    @Column(name = "status")
    private ReturnStatus status = ReturnStatus.PENDING;

    @Column(name = "createdat", insertable = false, updatable = false)
    private OffsetDateTime createdat;

    // Getters and Setters...
    public Integer getReturnOrderId() { return returnOrderId; }
    public void setReturnOrderId(Integer returnOrderId) { this.returnOrderId = returnOrderId; }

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
}
