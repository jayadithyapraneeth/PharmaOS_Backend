package com.springboot.pharmaos.pharmaos_backend.dto;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;

public record CheckoutResponseDTO(
        String orderId, // this is the Parent Checkout ID (e.g. ORD_2026_A91B2C)
        String buyerId,
        BigDecimal totalCheckoutAmount,
        List<OrderPackageResponseDTO> packages,//this contains the cart items specific to the seller
        OffsetDateTime createdAt
        //List<SellerOrderPackageRequestDTO> packages//this contains the cart items specific to the seller
) {}
