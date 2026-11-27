package com.springboot.pharmaos.pharmaos_backend.service;

import com.springboot.pharmaos.pharmaos_backend.dto.OrderRequestDTO;
import com.springboot.pharmaos.pharmaos_backend.entity.OrderHistory;
import com.springboot.pharmaos.pharmaos_backend.entity.OrderItemStructure;
import com.springboot.pharmaos.pharmaos_backend.entity.OrderStatus;
import com.springboot.pharmaos.pharmaos_backend.entity.UserDetails;
import com.springboot.pharmaos.pharmaos_backend.repository.DynamicStockRecordRepository;
import com.springboot.pharmaos.pharmaos_backend.repository.OrderHistoryRepository;
import com.springboot.pharmaos.pharmaos_backend.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
@Transactional
public class OrderService {

    private final OrderHistoryRepository orderHistoryRepository;
    private final UserRepository UserRepository;
    private final DynamicStockRecordRepository stockViewRepository;

    public OrderService(OrderHistoryRepository orderHistoryRepository,
                        UserRepository UserRepository,
                        DynamicStockRecordRepository stockViewRepository) {
        this.orderHistoryRepository = orderHistoryRepository;
        this.UserRepository = UserRepository;
        this.stockViewRepository = stockViewRepository;
    }

    public OrderHistory placeOrder(OrderRequestDTO orderDTO) throws IllegalArgumentException, IllegalStateException{
        // 1. Validate Buyer existence
        UserDetails buyer = UserRepository.findById(orderDTO.buyerId())
                .orElseThrow(() -> new IllegalArgumentException("Buyer not found with ID: " + orderDTO.buyerId()));

        // 2. Validate Items
        if (orderDTO.items() == null || orderDTO.items().isEmpty()) {
            throw new IllegalArgumentException("Order must contain at least one item.");
        }

        BigDecimal calculatedTotal = BigDecimal.ZERO;

        for (OrderItemStructure item : orderDTO.items()) { //if any of the product is not available, then the order cannot be placed successfully
            if (item.getQuantity() == null || item.getQuantity() <= 0) {
                throw new IllegalArgumentException("Quantity must be greater than zero for product: " + item.getProductid());
            }

            Long availableStock = stockViewRepository.findAvailableQuantityByProductId(item.getProductid()).orElse(0L);
            if (availableStock < item.getQuantity()) {
                throw new IllegalStateException("Insufficient stock for Product ID: " + item.getProductid()
                        + ". Requested: " + item.getQuantity() + ", Available: " + availableStock);
            }

            BigDecimal itemTotal = item.getUnitprice().multiply(BigDecimal.valueOf(item.getQuantity()));
            calculatedTotal = calculatedTotal.add(itemTotal);
        }

        // 3. Construct and Persist Order
        OrderHistory order = new OrderHistory();
        order.setBuyer(buyer);
        order.setSellerrole(orderDTO.sellerRole());
        order.setOrderitems(orderDTO.items());
        order.setTotalamount(calculatedTotal);
        order.setStatus(OrderStatus.PENDING);//the status will be updated with POST requests from the logistics team

        // Database trigger 'process_order_validation_routing' executes BEFORE INSERT automatically
        return orderHistoryRepository.save(order);
    }

    @Transactional(readOnly = true)
    public List<OrderHistory> getOrderHistoryForBuyer(Integer buyerId) {
        return orderHistoryRepository.findByBuyer_UseridOrderByDateDesc(buyerId);
    }

    @Transactional(readOnly = true)
    public OrderHistory getOrderById(Integer orderId) {
        return orderHistoryRepository.findById(orderId)
                .orElseThrow(() -> new IllegalArgumentException("Order not found with ID: " + orderId));
    }

    public OrderHistory updateOrderStatus(Integer orderId, OrderStatus newStatus) {
        OrderHistory order = getOrderById(orderId);
        order.setStatus(newStatus);
        return orderHistoryRepository.save(order);
    }
}