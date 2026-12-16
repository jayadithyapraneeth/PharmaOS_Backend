package com.springboot.pharmaos.pharmaos_backend.service;

import com.springboot.pharmaos.pharmaos_backend.dto.*;
import com.springboot.pharmaos.pharmaos_backend.entity.*;
import com.springboot.pharmaos.pharmaos_backend.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.OffsetDateTime;
import java.time.Year;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;


@Service
@Transactional
public class OrderService {

    private final CheckoutRepository checkoutRepository;
    private final OrderHistoryRepository orderHistoryRepository;
    private final UserRepository userRepository;
    private final BProductRepository bProductRepository;
    private final MProductRepository mProductRepository;
    private final StockReservationService stockReservationService;

    public OrderService(CheckoutRepository checkoutRepository,
                        OrderHistoryRepository orderHistoryRepository,
                        UserRepository userRepository,
                        BProductRepository bProductRepository,
                        MProductRepository mProductRepository,
                        StockReservationService stockReservationService) {
        this.checkoutRepository = checkoutRepository;
        this.orderHistoryRepository = orderHistoryRepository;
        this.userRepository = userRepository;
        this.bProductRepository = bProductRepository;
        this.mProductRepository = mProductRepository;
        this.stockReservationService = stockReservationService;
    }

    public CheckoutResponseDTO processGroupedCheckout(String authenticatedUserId, CheckoutRequestDTO checkoutDTO) {

        validateCheckoutFinancials(checkoutDTO);

        // 1. Verify buyer exists and matches JWT identity
        UserDetails buyer = userRepository.findById(authenticatedUserId)
                .orElseThrow(() -> new IllegalArgumentException("Buyer account not found: " + authenticatedUserId));

        if (!"ACTIVE".equalsIgnoreCase(buyer.getAccountstatus())) {
            throw new IllegalStateException("Account must be ACTIVE to place checkouts.");
        }

        if (checkoutDTO.packages() == null || checkoutDTO.packages().isEmpty()) {//checking the cart
            throw new IllegalArgumentException("Checkout must contain at least one seller package.");
        }

        // 2. Generate backend-controlled parent checkout ID (e.g. ORD_2026_9A8B7C)
        String parentOrderId = "ORD_" + Year.now().getValue() + "_" + UUID.randomUUID().toString().substring(0, 6).toUpperCase();

        BigDecimal grandTotal = BigDecimal.ZERO;
        List<OrderHistory> savedPackages = new ArrayList<>();

        // 4. Save Parent Checkout
        Checkout parentCheckout = new Checkout();
        parentCheckout.setOrderId(parentOrderId);
        parentCheckout.setBuyer(buyer);
        parentCheckout.setTotalCheckoutAmount(grandTotal);
        checkoutRepository.save(parentCheckout);

        // 3. Process each seller package in a single transaction
        for (SellerOrderPackageRequestDTO pkgDTO : checkoutDTO.packages()) {
            UserDetails seller = userRepository.findById(pkgDTO.sellerId())
                    .orElseThrow(() -> new IllegalArgumentException("Seller not found: " + pkgDTO.sellerId()));

            BigDecimal packageSubtotal = BigDecimal.ZERO;

            for (OrderItemStructure item : pkgDTO.items()) {
                if (item.getQuantity() == null || item.getQuantity() <= 0) {
                    throw new IllegalArgumentException("Quantity must be greater than zero for product: " + item.getProductid());
                }

                // Verify catalog existence and fetch DB unit price (never trust client prices!)
                BigDecimal dbPrice;
                int moq;

                if (pkgDTO.sellerRole() == UserRole.BRAND) {
                    BProductDetailsId bId = new BProductDetailsId(seller.getUserid(), item.getProductid());
                    BProductDetails bProduct = bProductRepository.findById(bId)
                            .orElseThrow(() -> new IllegalArgumentException("Brand product not found: " + item.getProductid() + " for brand " + seller.getUserid()));
                    dbPrice = bProduct.getUnitprice();
                    moq = bProduct.getMinorderquantity();
                } else {
                    MProductDetailsId mId = new MProductDetailsId(seller.getUserid(), item.getProductid());
                    MProductDetails mProduct = mProductRepository.findById(mId)
                            .orElseThrow(() -> new IllegalArgumentException("Manufacturer product not found: " + item.getProductid() + " for manufacturer " + seller.getUserid()));
                    dbPrice = mProduct.getUnitprice();
                    moq = mProduct.getMinorderquantity();
                }

                if (item.getQuantity() < moq) {
                    throw new IllegalArgumentException("Requested quantity " + item.getQuantity() + " is below MOQ (" + moq + ") for product: " + item.getProductid());
                }

                item.setUnitprice(dbPrice); // Override client-submitted price
                packageSubtotal = packageSubtotal.add(dbPrice.multiply(BigDecimal.valueOf(item.getQuantity())));

            }

            BigDecimal logistics = pkgDTO.logisticsCost() != null ? pkgDTO.logisticsCost() : BigDecimal.ZERO;
            BigDecimal packageTotal = packageSubtotal.add(logistics);
            grandTotal = grandTotal.add(packageTotal);

            OrderHistory packageEntity = new OrderHistory();
            packageEntity.setId(new OrderHistoryId(parentOrderId, seller.getUserid()));
            packageEntity.setBuyer(buyer);
            packageEntity.setSellerrole(pkgDTO.sellerRole());
            packageEntity.setOrderitems(pkgDTO.items());
            packageEntity.setSubtotalAmount(packageSubtotal);
            packageEntity.setLogisticsCost(logistics);
            packageEntity.setDeliveryAddress(pkgDTO.deliveryAddress());
            packageEntity.setRequestedDeliveryDate(pkgDTO.requestedDeliveryDate());
            packageEntity.setStatus(OrderStatus.PENDING);

            savedPackages.add(orderHistoryRepository.saveAndFlush(packageEntity));

            for(OrderItemStructure item : pkgDTO.items()) {
                stockReservationService.reserveStockFEFO(
                        parentOrderId, seller.getUserid(), pkgDTO.sellerRole(),
                        item.getProductid(), item.getQuantity()
                );
            }

        }

        //update the grand total, after calculating all the sub-totals
        parentCheckout.setTotalCheckoutAmount(grandTotal);
        checkoutRepository.save(parentCheckout);

        List<OrderPackageResponseDTO> packageDtos = savedPackages.stream().map(p -> new OrderPackageResponseDTO(
                p.getId().getOrderId(), p.getId().getSellerId(), p.getSellerrole(), p.getStatus(),
                p.getSubtotalAmount(), p.getLogisticsCost(), p.getOrderitems(), p.getDeliveryAddress(),
                p.getRequestedDeliveryDate(), p.getDeliveryDeducted()
        )).toList();

        return new CheckoutResponseDTO(parentOrderId, buyer.getUserid(), grandTotal, packageDtos, OffsetDateTime.now());
    }

    @Transactional(readOnly = true)
    public List<OrderHistory> getOrderHistoryForBuyer(String buyerId) {
        List<OrderHistory> orders = orderHistoryRepository.findByBuyer_UseridOrderByDateDesc(buyerId);
        orders.forEach(o -> { if (o.getBuyer() != null) o.getBuyer().getFullname(); });
        return orders;
    }

    @Transactional(readOnly = true)
    public List<OrderHistory> getOrderHistoryForSeller(String sellerId) {
        List<OrderHistory> orders = orderHistoryRepository.findBySeller_UseridOrderByDateDesc(sellerId);
        orders.forEach(o -> { if (o.getBuyer() != null) o.getBuyer().getFullname(); });
        return orders;
    }

    public OrderPackageResponseDTO updatePackageStatus(String authenticatedUserId, String orderId, String sellerId, OrderStatus newStatus, String cancellationReason) {
        OrderHistoryId id = new OrderHistoryId(orderId, sellerId);
        OrderHistory orderPackage = orderHistoryRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Order package not found: " + orderId));

        if (!orderPackage.getSeller().getUserid().equals(authenticatedUserId) && !"ADM_2026_001".equals(authenticatedUserId)) {
            throw new IllegalStateException("Unauthorized: Only the designated seller or admin can update status.");
        }

        OrderStatus currentStatus = orderPackage.getStatus();
        if (currentStatus == OrderStatus.DELIVERED || currentStatus == OrderStatus.CANCELLED) {
            throw new IllegalStateException("Terminal order state cannot be changed.");
        }

        orderPackage.setStatus(newStatus);
        if (newStatus == OrderStatus.CANCELLED) {
            // Release active stock reservations for canceled package
            stockReservationService.releaseReservationsForOrder(orderId, sellerId);
        }

        OrderHistory saved = orderHistoryRepository.save(orderPackage);

//        return new OrderPackageResponseDTO(
//                saved.getId().getOrderId(), saved.getId().getSellerId(), saved.getSellerrole(), saved.getStatus(),
//                saved.getSubtotalAmount(), saved.getLogisticsCost(), saved.getOrderitems(), saved.getDeliveryAddress(),
//                saved.getRequestedDeliveryDate(), saved.getDeliveryDeducted()
//        );
        return mapToPackageResponseDTO(saved);
    }

    // Helper method in OrderService.java
    private OrderPackageResponseDTO mapToPackageResponseDTO(OrderHistory saved) {
        return new OrderPackageResponseDTO(
                saved.getId().getOrderId(),
                saved.getId().getSellerId(),
                saved.getSellerrole(),
                saved.getStatus(),
                saved.getSubtotalAmount(),
                saved.getLogisticsCost(),
                saved.getOrderitems(),
                saved.getDeliveryAddress(),
                saved.getRequestedDeliveryDate(),
                saved.getDeliveryDeducted()
        );
    }

    @Transactional(readOnly = true)
    public OrderHistory getOrderById(OrderHistoryId orderId) {
        return orderHistoryRepository.findById(orderId)
                .orElseThrow(() -> new IllegalArgumentException("Order not found with ID: " + orderId));
    }

    private void validateCheckoutFinancials(CheckoutRequestDTO dto) {
        BigDecimal calculatedGrandTotal = BigDecimal.ZERO;
        BigDecimal defaultLogisticsCost = new BigDecimal("50.00");
        BigDecimal gstRate = new BigDecimal("0.18"); // Standard 18% Pharmaceutical GST

        for (SellerOrderPackageRequestDTO pkg : dto.packages()) {
            BigDecimal packageItemSubtotal = BigDecimal.ZERO;

            for (OrderItemStructure item : pkg.items()) {
                BigDecimal lineTotal = item.getUnitprice().multiply(BigDecimal.valueOf(item.getQuantity()));
                packageItemSubtotal = packageItemSubtotal.add(lineTotal);
            }

            // Apply 18% GST on package item subtotal
            BigDecimal packageTax = packageItemSubtotal.multiply(gstRate).setScale(2, RoundingMode.HALF_UP);
            BigDecimal packageLogistics = pkg.logisticsCost() != null ? pkg.logisticsCost() : defaultLogisticsCost;

            // Package Total = Items Subtotal + 18% GST + Logistics
            BigDecimal expectedPackageTotal = packageItemSubtotal.add(packageTax).add(packageLogistics);
            calculatedGrandTotal = calculatedGrandTotal.add(expectedPackageTotal);
        }

        calculatedGrandTotal = calculatedGrandTotal.setScale(2, RoundingMode.HALF_UP);
        BigDecimal submittedTotal = dto.totalCheckoutAmount().setScale(2, RoundingMode.HALF_UP);

        if (submittedTotal.subtract(calculatedGrandTotal).abs().compareTo(new BigDecimal("0.01")) > 0) {
            throw new IllegalArgumentException(String.format(
                    "Checkout financial validation failed: Submitted Grand Total = %s, Calculated (with 18%% GST) = %s",
                    submittedTotal, calculatedGrandTotal
            ));
        }
    }

}







//@Service
//@Transactional
//public class OrderService {
//
//    private final OrderHistoryRepository orderHistoryRepository;
//    private final UserRepository UserRepository;
//    private final DynamicStockRecordRepository stockViewRepository;

//    public OrderService(OrderHistoryRepository orderHistoryRepository,
//                        UserRepository UserRepository,
//                        DynamicStockRecordRepository stockViewRepository) {
//        this.orderHistoryRepository = orderHistoryRepository;
//        this.UserRepository = UserRepository;
//        this.stockViewRepository = stockViewRepository;
//    }
//
//    public OrderHistory placeOrder(OrderRequestDTO orderDTO) throws IllegalArgumentException, IllegalStateException{
//        // 1. Validate Buyer existence
//        UserDetails buyer = UserRepository.findById(orderDTO.buyerId())
//                .orElseThrow(() -> new IllegalArgumentException("Buyer not found with ID: " + orderDTO.buyerId()));
//
//        // 2. Validate Items
//        if (orderDTO.items() == null || orderDTO.items().isEmpty()) {
//            throw new IllegalArgumentException("Order must contain at least one item.");
//        }
//
//        BigDecimal calculatedTotal = BigDecimal.ZERO;
//
//        for (OrderItemStructure item : orderDTO.items()) { //if any of the product is not available, then the order cannot be placed successfully
//            if (item.getQuantity() == null || item.getQuantity() <= 0) {
//                throw new IllegalArgumentException("Quantity must be greater than zero for product: " + item.getProductid());
//            }
//
//            Long availableStock = stockViewRepository.findAvailableQuantityByProductId(item.getProductid()).orElse(0L);
//            if (availableStock < item.getQuantity()) {
//                throw new IllegalStateException("Insufficient stock for Product ID: " + item.getProductid()
//                        + ". Requested: " + item.getQuantity() + ", Available: " + availableStock);
//            }
//
//            BigDecimal itemTotal = item.getUnitprice().multiply(BigDecimal.valueOf(item.getQuantity()));
//            calculatedTotal = calculatedTotal.add(itemTotal);
//        }
//
//        // 3. Construct and Persist Order
//        OrderHistory order = new OrderHistory();
//        order.setBuyer(buyer);
//        order.setSellerrole(orderDTO.sellerRole());
//        order.setOrderitems(orderDTO.items());
//        order.setTotalamount(calculatedTotal);
//        order.setStatus(OrderStatus.PENDING);//the status will be updated with POST requests from the logistics team
//
//        // Database trigger 'process_order_validation_routing' executes BEFORE INSERT automatically
//        return orderHistoryRepository.save(order);
//    }
//
//    @Transactional(readOnly = true)
//    public List<OrderHistory> getOrderHistoryForBuyer(String buyerId) {
//        return orderHistoryRepository.findByBuyer_UseridOrderByDateDesc(buyerId);
//    }
//
//    @Transactional(readOnly = true)
//    public OrderHistory getOrderById(OrderHistoryId orderId) {
//        return orderHistoryRepository.findById(orderId)
//                .orElseThrow(() -> new IllegalArgumentException("Order not found with ID: " + orderId));
//    }
//
//    public OrderHistory updateOrderStatus(OrderHistoryId orderId, OrderStatus newStatus) {
//        OrderHistory order = getOrderById(orderId);
//        order.setStatus(newStatus);
//        return orderHistoryRepository.save(order);
//    }
//}