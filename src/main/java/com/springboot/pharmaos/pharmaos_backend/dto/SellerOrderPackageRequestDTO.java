package com.springboot.pharmaos.pharmaos_backend.dto;

import com.springboot.pharmaos.pharmaos_backend.entity.OrderItemStructure;
import com.springboot.pharmaos.pharmaos_backend.entity.UserRole;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record SellerOrderPackageRequestDTO(
        String sellerId,
        UserRole sellerRole,
        List<OrderItemStructure> items,
        BigDecimal subtotalAmount,
        BigDecimal logisticsCost,
        String deliveryAddress,
        LocalDate requestedDeliveryDate
) {}