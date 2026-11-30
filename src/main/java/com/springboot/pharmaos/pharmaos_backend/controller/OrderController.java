package com.springboot.pharmaos.pharmaos_backend.controller;

import com.springboot.pharmaos.pharmaos_backend.dto.OrderRequestDTO;
import com.springboot.pharmaos.pharmaos_backend.dto.ReturnOrderRequestDTO;
import com.springboot.pharmaos.pharmaos_backend.entity.OrderHistory;
import com.springboot.pharmaos.pharmaos_backend.entity.OrderStatus;
import com.springboot.pharmaos.pharmaos_backend.entity.ReturnedOrders;
import com.springboot.pharmaos.pharmaos_backend.service.OrderService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/pharmaos1/orders")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    // Post order statelessly from Android client
    @PostMapping
    public ResponseEntity<OrderHistory> placeOrder(@RequestBody OrderRequestDTO orderDTO) {
        OrderHistory newOrder = orderService.placeOrder(orderDTO);
        if(newOrder == null){
            return ResponseEntity.status(404).body(null);
        }
        return ResponseEntity.status(HttpStatus.CREATED).body(newOrder);
    }

    @PostMapping("/returns")
    public ResponseEntity<ReturnedOrders> returnOrder(@RequestBody ReturnOrderRequestDTO returnDTO) {
        ReturnedOrders returnRecord = orderService.returnOrder(returnDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(returnRecord);
    }

    // Retrieve order details by ID
    @GetMapping("/{orderId}")
    public ResponseEntity<OrderHistory> getOrderById(@PathVariable("orderId") Integer orderId) {
        return ResponseEntity.ok(orderService.getOrderById(orderId));
    }

    // Retrieve order history for a specific Stockist/Buyer
    @GetMapping("/buyer/{buyerId}")
    public ResponseEntity<List<OrderHistory>> getOrderHistoryForBuyer(@PathVariable("buyerId") Integer buyerId) {
        return ResponseEntity.ok(orderService.getOrderHistoryForBuyer(buyerId));
    }

    // Update order status (Admin / Seller action)
    @PatchMapping("/{orderId}/status")//it is for partial updates
    public ResponseEntity<OrderHistory> updateOrderStatus(@PathVariable("orderId") Integer orderId, @RequestParam("status") OrderStatus status) {
        return ResponseEntity.ok(orderService.updateOrderStatus(orderId, status));
    }
}