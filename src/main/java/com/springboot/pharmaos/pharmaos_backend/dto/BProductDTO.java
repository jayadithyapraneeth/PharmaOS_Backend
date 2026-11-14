package com.springboot.pharmaos.pharmaos_backend.dto;

import java.math.BigDecimal;

public record BProductDTO(
        String productid,
        String productname,
        String brandname,
        String saltcomposition,
        Short drugstrength,
        String dosageform,
        String therapeuticcategory,
        Integer manufacturerId,
        BigDecimal unitprice,
        Integer minorderquantity,
        Integer availablequantity,
        Boolean isavailable
) { }
