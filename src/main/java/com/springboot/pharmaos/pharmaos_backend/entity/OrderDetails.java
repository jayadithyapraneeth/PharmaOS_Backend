package com.springboot.pharmaos.pharmaos_backend.entity;


import jakarta.persistence.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
//import org.springframework.data.annotation.Id;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;

@Entity
@Table(name = "orderdetails")
public class OrderDetails {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "orderid")
    private Integer orderid;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "buyerid", nullable = false)
    private UserDetails buyer;

    @Column(name = "date", insertable = false, updatable = false)
    private OffsetDateTime date;

    @Enumerated(EnumType.STRING)
    @Column(name = "status")
    private OrderStatus status = OrderStatus.PENDING;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "orderitems", nullable = false, columnDefinition = "jsonb")
    private List<OrderItemStructure> orderitems;

    @Column(name = "totalamount", nullable = false, precision = 12, scale = 2)
    private BigDecimal totalamount = BigDecimal.ZERO;

    @Enumerated(EnumType.STRING)
    @Column(name = "sellerrole", nullable = false)
    private UserRole sellerrole;

    @Column(name = "updatedat", insertable = false, updatable = false)
    private OffsetDateTime updatedat;

    // Getters and Setters...
    public Integer getOrderid() { return orderid; }
    public void setOrderid(Integer orderid) { this.orderid = orderid; }

    public UserDetails getBuyer() { return buyer; }
    public void setBuyer(UserDetails buyer) { this.buyer = buyer; }

    public OrderStatus getStatus() { return status; }
    public void setStatus(OrderStatus status) { this.status = status; }

    public List<OrderItemStructure> getOrderitems() { return orderitems; }
    public void setOrderitems(List<OrderItemStructure> orderitems) { this.orderitems = orderitems; }

    public BigDecimal getTotalamount() { return totalamount; }
    public void setTotalamount(BigDecimal totalamount) { this.totalamount = totalamount; }

    public UserRole getSellerrole() { return sellerrole; }
    public void setSellerrole(UserRole sellerrole) { this.sellerrole = sellerrole; }
}
