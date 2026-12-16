package com.springboot.pharmaos.pharmaos_backend.dto;

import com.springboot.pharmaos.pharmaos_backend.entity.OrderItemStructure;
import com.springboot.pharmaos.pharmaos_backend.entity.OrderStatus;
import com.springboot.pharmaos.pharmaos_backend.entity.UserRole;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record OrderPackageResponseDTO(
        String orderId,
        String sellerId,
        UserRole sellerRole,
        OrderStatus status,
        BigDecimal subtotalAmount,
        BigDecimal logisticsCost,
        List<OrderItemStructure> items,
        String deliveryAddress,
        LocalDate requestedDeliveryDate,
        Boolean deliveryDeducted

) {}
