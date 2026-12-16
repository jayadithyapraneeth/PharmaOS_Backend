package com.springboot.pharmaos.pharmaos_backend.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.io.Serializable;
import java.util.Objects;

@Embeddable
public class DynamicStockRecordId implements Serializable {

    @Enumerated(EnumType.STRING)
    @Column(name = "productsource")
    @JdbcTypeCode(SqlTypes.NAMED_ENUM)
    private UserRole productsource;

    @Column(name = "seller_id", length = 50)
    private String sellerId;

    @Column(name = "productid", length = 50)
    private String productId;

    public DynamicStockRecordId() {}

    public DynamicStockRecordId(UserRole productsource, String sellerId, String productId) {
        this.productsource = productsource;
        this.sellerId = sellerId;
        this.productId = productId;
    }

    public UserRole getProductsource() { return productsource; }
    public void setProductsource(UserRole productsource) { this.productsource = productsource; }

    public String getSellerId() { return sellerId; }
    public void setSellerId(String sellerId) { this.sellerId = sellerId; }

    public String getProductId() { return productId; }
    public void setProductId(String productId) { this.productId = productId; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        DynamicStockRecordId that = (DynamicStockRecordId) o;
        return productsource == that.productsource &&
                Objects.equals(sellerId, that.sellerId) &&
                Objects.equals(productId, that.productId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(productsource, sellerId, productId);
    }
}
