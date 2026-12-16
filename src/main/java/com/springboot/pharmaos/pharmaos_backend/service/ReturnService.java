package com.springboot.pharmaos.pharmaos_backend.service;

import com.springboot.pharmaos.pharmaos_backend.dto.ReturnOrderRequestDTO;
import com.springboot.pharmaos.pharmaos_backend.entity.*;
import com.springboot.pharmaos.pharmaos_backend.repository.OrderHistoryRepository;
import com.springboot.pharmaos.pharmaos_backend.repository.ReturnedOrdersRepository;
import com.springboot.pharmaos.pharmaos_backend.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class ReturnService {

    private final ReturnedOrdersRepository returnRepository;
    private final OrderHistoryRepository orderHistoryRepository;
    private final UserRepository userRepository;

    public ReturnService(ReturnedOrdersRepository returnRepository,
                         OrderHistoryRepository orderHistoryRepository,
                         UserRepository userRepository) {
        this.returnRepository = returnRepository;
        this.orderHistoryRepository = orderHistoryRepository;
        this.userRepository = userRepository;
    }

    public ReturnedOrders requestReturn(String authenticatedUserId, ReturnOrderRequestDTO returnDTO) {
        OrderHistoryId packageId = new OrderHistoryId(returnDTO.orderId(), returnDTO.sellerId());
        OrderHistory orderPackage = orderHistoryRepository.findById(packageId)
                .orElseThrow(() -> new IllegalArgumentException("Order package not found: " + returnDTO.orderId()));

        // 1. Ownership & Role Validation
        if (!orderPackage.getBuyer().getUserid().equals(authenticatedUserId)) {
            throw new IllegalStateException("Unauthorized: You can only request returns for your own orders.");
        }

        // 2. Package Fulfillment Status Check (Delivered Only)
        if (orderPackage.getStatus() != OrderStatus.DELIVERED) {
            throw new IllegalStateException("Returns are permitted strictly for DELIVERED order packages.");
        }

        // 3. Duplicate Active Return Check
        List<ReturnedOrders> existingReturns = returnRepository.findByOrderIdAndSellerId(returnDTO.orderId(), returnDTO.sellerId());
        boolean hasActiveReturn = existingReturns.stream()
                .anyMatch(r -> r.getStatus() == ReturnStatus.PENDING || r.getStatus() == ReturnStatus.APPROVED);
        if (hasActiveReturn) {
            throw new IllegalStateException("An active return request already exists for this order package.");
        }

        // 4. Validate Non-Empty Returned Items
        if (returnDTO.returnedItems() == null || returnDTO.returnedItems().isEmpty()) {
            throw new IllegalArgumentException("Return request must contain at least one returned item.");
        }

        ReturnedOrders returnRecord = new ReturnedOrders();
        returnRecord.setOrderId(returnDTO.orderId());
        returnRecord.setSellerId(returnDTO.sellerId());
        returnRecord.setBuyer(orderPackage.getBuyer());
        returnRecord.setOrder(orderPackage);
        returnRecord.setReturneditems(returnDTO.returnedItems());
        returnRecord.setReason(returnDTO.reason());
        returnRecord.setStatus(ReturnStatus.PENDING);
        returnRecord.setReceived(false);
        returnRecord.setResellable(false);

        return returnRepository.save(returnRecord);
    }

    @Transactional(readOnly = true)
    public List<ReturnedOrders> getReturnsForBuyer(String authenticatedUserId, String buyerId) {
        if (!authenticatedUserId.equals(buyerId)) {
            throw new IllegalStateException("Unauthorized: You cannot access return records for another buyer.");
        }
        return returnRepository.findByBuyer_UseridOrderByCreatedatDesc(buyerId);
    }

    @Transactional(readOnly = true)
    public List<ReturnedOrders> getReturnsForSeller(String authenticatedUserId, String sellerId) {
        if (!authenticatedUserId.equals(sellerId)) {
            throw new IllegalStateException("Unauthorized: You cannot access incoming return records for another seller.");
        }
        return returnRepository.findBySellerIdOrderByCreatedatDesc(sellerId);
    }

    public ReturnedOrders updateReturnStatus(String authenticatedUserId, Long returnId, ReturnStatus newStatus, String comments) {
        ReturnedOrders returnRecord = returnRepository.findById(returnId)
                .orElseThrow(() -> new IllegalArgumentException("Return record not found with ID: " + returnId));

        if (!returnRecord.getSellerId().equals(authenticatedUserId)) {
            throw new IllegalStateException("Unauthorized: Only the designated seller can modify return status.");
        }

        returnRecord.setStatus(newStatus);
        if (newStatus == ReturnStatus.COMPLETED) {
            returnRecord.setReceived(true);
        }
        return returnRepository.save(returnRecord);
    }

}