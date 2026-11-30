package com.springboot.pharmaos.pharmaos_backend.repository;

import com.springboot.pharmaos.pharmaos_backend.entity.ReturnedOrders;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ReturnedOrdersRepository extends JpaRepository<ReturnedOrders, Integer> {
    List<ReturnedOrders> findByBuyer_Userid(Integer buyerId);
    List<ReturnedOrders> findBySeller_Userid(Integer sellerId);
}
