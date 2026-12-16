package com.springboot.pharmaos.pharmaos_backend.dto;

import java.math.BigDecimal;
import java.util.List;

public record CheckoutRequestDTO(
        String buyerId,
        List<SellerOrderPackageRequestDTO> packages,//this contains the cart items specific to the seller
        BigDecimal totalCheckoutAmount
) {}
