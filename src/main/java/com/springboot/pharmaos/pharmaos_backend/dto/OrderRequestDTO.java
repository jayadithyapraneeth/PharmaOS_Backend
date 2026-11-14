package com.springboot.pharmaos.pharmaos_backend.dto;

import com.springboot.pharmaos.pharmaos_backend.entity.OrderItemStructure;
import com.springboot.pharmaos.pharmaos_backend.entity.UserRole;

import java.math.BigDecimal;
import java.util.List;

public record OrderRequestDTO(
        Integer buyerId,
        UserRole sellerRole,
        List<OrderItemStructure> items,
        BigDecimal totalAmount
) {
}
