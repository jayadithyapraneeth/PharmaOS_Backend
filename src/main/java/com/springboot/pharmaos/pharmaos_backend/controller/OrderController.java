package com.springboot.pharmaos.pharmaos_backend.controller;

import com.springboot.pharmaos.pharmaos_backend.dto.*;
import com.springboot.pharmaos.pharmaos_backend.entity.*;
import com.springboot.pharmaos.pharmaos_backend.service.OrderService;
import com.springboot.pharmaos.pharmaos_backend.service.ReturnService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;


@RestController
@RequestMapping("/api/pharmaos1/orders")
public class OrderController {

    private final OrderService orderService;
    private final ReturnService returnService;

    public OrderController(OrderService orderService, ReturnService returnService) {
        this.orderService = orderService;
        this.returnService = returnService;
    }

    // 1. Multi-Seller Grouped Checkout Endpoint
    @PostMapping("/checkout")
    public ResponseEntity<CheckoutResponseDTO> processCheckout(
            Authentication authentication,
            @RequestBody CheckoutRequestDTO checkoutDTO) {
        String authenticatedUserId = (String) authentication.getPrincipal();
        CheckoutResponseDTO response = orderService.processGroupedCheckout(authenticatedUserId, checkoutDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // 2. Fetch Order Details by Composite Key
    @GetMapping("/{orderId}")
    public ResponseEntity<OrderHistory> getOrderById(
            @PathVariable("orderId") String orderId,
            @RequestParam("sellerId") String sellerId) {
        OrderHistoryId id = new OrderHistoryId(orderId, sellerId);
        return ResponseEntity.ok(orderService.getOrderById(id));
    }

    // 3. Retrieve Order History for Buyer
    @GetMapping("/buyer/{buyerId}")
    public ResponseEntity<List<OrderHistory>> getOrderHistoryForBuyer(@PathVariable("buyerId") String buyerId) {
        return ResponseEntity.ok(orderService.getOrderHistoryForBuyer(buyerId));
    }

    // 4. Retrieve Incoming Orders for Seller
    @GetMapping("/seller/{sellerId}")
    public ResponseEntity<List<OrderHistory>> getOrderHistoryForSeller(@PathVariable("sellerId") String sellerId) {
        return ResponseEntity.ok(orderService.getOrderHistoryForSeller(sellerId));
    }

    // 5. Update Seller Package Status (Seller / Admin Action)
    @PatchMapping("/{orderId}/status")
    public ResponseEntity<OrderPackageResponseDTO> updatePackageStatus(
            Authentication authentication,
            @PathVariable("orderId") String orderId,
            @RequestParam("sellerId") String sellerId,
            @RequestParam("status") OrderStatus newStatus,
            @RequestParam(value = "cancellationReason", required = false) String cancellationReason) {
        String authenticatedUserId = (String) authentication.getPrincipal();
        OrderPackageResponseDTO updated = orderService.updatePackageStatus(authenticatedUserId, orderId, sellerId, newStatus, cancellationReason);
        return ResponseEntity.ok(updated);
    }

    // 6. Return Request Endpoint
    @PostMapping("/returns")
    public ResponseEntity<ReturnedOrders> requestReturn(
            Authentication authentication,
            @RequestBody ReturnOrderRequestDTO returnDTO) {
        String authenticatedUserId = (String) authentication.getPrincipal();
        ReturnedOrders returnRecord = returnService.requestReturn(authenticatedUserId, returnDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(returnRecord);
    }

    @GetMapping("/returns/buyer/{buyerId}")
    public ResponseEntity<List<ReturnedOrders>> getReturnsForBuyer(
            Authentication authentication,
            @PathVariable("buyerId") String buyerId) {
        String authenticatedUserId = (String) authentication.getPrincipal();
        List<ReturnedOrders> buyerReturns = returnService.getReturnsForBuyer(authenticatedUserId, buyerId);
        return ResponseEntity.ok(buyerReturns);
    }

    @GetMapping("/returns/seller/{sellerId}")
    public ResponseEntity<List<ReturnedOrders>> getReturnsForSeller(
            Authentication authentication,
            @PathVariable("sellerId") String sellerId) {
        String authenticatedUserId = (String) authentication.getPrincipal();
        List<ReturnedOrders> sellerReturns = returnService.getReturnsForSeller(authenticatedUserId, sellerId);
        return ResponseEntity.ok(sellerReturns);
    }

    @PatchMapping("/returns/{returnId}/status")
    public ResponseEntity<ReturnedOrders> updateReturnStatus(
            Authentication authentication,
            @PathVariable("returnId") Long returnId,
            @RequestParam("status") ReturnStatus status,
            @RequestParam(name = "comments", required = false) String comments) {
        String authenticatedUserId = (String) authentication.getPrincipal();
        ReturnedOrders updated = returnService.updateReturnStatus(authenticatedUserId, returnId, status, comments);
        return ResponseEntity.ok(updated);
    }

}




//@RestController
//@RequestMapping("/api/pharmaos1/orders")
//public class OrderController {
//
//    private final OrderService orderService;
//
//    public OrderController(OrderService orderService) {
//        this.orderService = orderService;
//    }
//
//    // Post order statelessly from Android client
//    @PostMapping("newOrder")
//    public ResponseEntity<OrderHistory> placeOrder(@RequestBody OrderRequestDTO orderDTO) {
//        OrderHistory newOrder = orderService.placeOrder(orderDTO);
//        if(newOrder == null){
//            return ResponseEntity.status(404).body(null);
//        }
//        return ResponseEntity.status(HttpStatus.CREATED).body(newOrder);
//    }
//
//    @PostMapping("/returns")
//    public ResponseEntity<ReturnedOrders> returnOrder(@RequestBody ReturnOrderRequestDTO returnDTO) {
//        ReturnedOrders returnRecord = orderService.returnOrder(returnDTO);
//        return ResponseEntity.status(HttpStatus.CREATED).body(returnRecord);
//    }
//
//    // Retrieve order details by ID
//    @GetMapping("/{orderId}")
//    public ResponseEntity<OrderHistory> getOrderById(@PathVariable("orderId") String orderId, @RequestParam("sellerId") String sellerId) {//we definitely need these two parameters, unless we cannot publish the OrderHistoryId to fetch the record
//        return ResponseEntity.ok(orderService.getOrderById(new OrderHistoryId(orderId, sellerId)));
//    }
//
//    // Retrieve order history for a specific Stockist/Buyer
//    @GetMapping("/buyer/{buyerId}")
//    public ResponseEntity<List<OrderHistory>> getOrderHistoryForBuyer(@PathVariable("buyerId") String buyerId) {
//        return ResponseEntity.ok(orderService.getOrderHistoryForBuyer(buyerId));
//    }
//
//    // Update order status (Admin / Seller action)
//    @PatchMapping("/{orderId}/status")//it is for partial updates
//    public ResponseEntity<OrderHistory> updateOrderStatus(@PathVariable("orderId") OrderHistoryId orderId, @RequestParam("status") OrderStatus status) {
//        return ResponseEntity.ok(orderService.updateOrderStatus(orderId, status));
//    }
//}