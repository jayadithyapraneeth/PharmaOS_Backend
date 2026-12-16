package com.springboot.pharmaos.pharmaos_backend.repository;

import com.springboot.pharmaos.pharmaos_backend.entity.ReturnedOrders;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ReturnedOrdersRepository extends JpaRepository<ReturnedOrders, Long> {
    List<ReturnedOrders> findByOrderIdAndSellerId(String orderId, String sellerId);
    List<ReturnedOrders> findByBuyer_UseridOrderByCreatedatDesc(String buyerId);//finding by buyer's userId which referenced from UserDetails entity userId
    List<ReturnedOrders> findBySellerIdOrderByCreatedatDesc(String sellerId);
}