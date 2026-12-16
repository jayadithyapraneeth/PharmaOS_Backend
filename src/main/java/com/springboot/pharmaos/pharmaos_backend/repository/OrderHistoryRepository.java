package com.springboot.pharmaos.pharmaos_backend.repository;

import com.springboot.pharmaos.pharmaos_backend.entity.OrderHistory;
import com.springboot.pharmaos.pharmaos_backend.entity.OrderHistoryId;
import com.springboot.pharmaos.pharmaos_backend.entity.OrderStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface OrderHistoryRepository extends JpaRepository<OrderHistory, OrderHistoryId> {
    List<OrderHistory> findByBuyer_Userid(String buyerId);
    List<OrderHistory> findByStatus(OrderStatus status);



    List<OrderHistory> findByBuyer_UseridOrderByDateDesc(String buyerId);
    List<OrderHistory> findBySeller_UseridOrderByDateDesc(String sellerId);
}
