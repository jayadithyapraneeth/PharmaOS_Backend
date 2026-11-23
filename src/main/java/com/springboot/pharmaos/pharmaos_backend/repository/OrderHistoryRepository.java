package com.springboot.pharmaos.pharmaos_backend.repository;

import com.springboot.pharmaos.pharmaos_backend.entity.OrderHistory;
import com.springboot.pharmaos.pharmaos_backend.entity.OrderStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface OrderHistoryRepository extends JpaRepository<OrderHistory, Integer> {
    List<OrderHistory> findByBuyer_Userid(Integer buyerId);
    List<OrderHistory> findByStatus(OrderStatus status);

    List<OrderHistory> findByBuyer_UseridOrderByDateDesc(Integer buyerId);
}
