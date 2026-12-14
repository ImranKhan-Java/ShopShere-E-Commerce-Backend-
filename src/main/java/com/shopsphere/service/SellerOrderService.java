package com.shopsphere.service;

import com.shopsphere.dto.responseDto.SellerOrderResponse;
import com.shopsphere.dto.responseDto.SellerOrderDetailResponse;
import com.shopsphere.dto.responseDto.SellerOrderItemResponse;
import com.shopsphere.entity.CustomerOrder;
import com.shopsphere.entity.OrderItem;
import com.shopsphere.entity.OrderStatus;
import com.shopsphere.entity.Product;
import com.shopsphere.entity.User;
import com.shopsphere.exception.ResourceNotFoundException;
import com.shopsphere.repository.OrderRepository;
import com.shopsphere.repository.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
public class SellerOrderService {

    private final OrderRepository orderRepository;
    private final UserRepository userRepository;

    public SellerOrderService(
            OrderRepository orderRepository,
            UserRepository userRepository
    ) {
        this.orderRepository = orderRepository;
        this.userRepository = userRepository;
    }

    // Get seller orders with optional status filter
    @Transactional(readOnly = true)
    public Page<SellerOrderResponse> getSellerOrders(
            String email,
            OrderStatus status,
            Pageable pageable
    ) {

        User seller = getApprovedSeller(email);

        Page<CustomerOrder> orders;

        if (status != null) {
            orders = orderRepository
                    .findDistinctByItems_Product_Seller_IdAndStatus(
                            seller.getId(),
                            status,
                            pageable
                    );
        } else {
            orders = orderRepository
                    .findDistinctByItems_Product_Seller_Id(
                            seller.getId(),
                            pageable
                    );
        }

        return orders.map(order -> mapToSellerOrderResponse(order, seller.getId()));
    }

    // Get seller-specific order details
    @Transactional(readOnly = true)
    public SellerOrderDetailResponse getSellerOrderDetails(
            String email,
            Long orderId
    ) {

        User seller = getApprovedSeller(email);

        CustomerOrder order = orderRepository
                .findDistinctByItems_Product_Seller_Id(
                        seller.getId(),
                        Pageable.unpaged()
                )
                .getContent()
                .stream()
                .filter(o -> o.getId().equals(orderId))
                .findFirst()
                .orElseThrow(() ->
                        new ResourceNotFoundException("Order not found"));

        List<SellerOrderItemResponse> items = order.getItems()
                .stream()
                .filter(item ->
                        item.getProduct().getSeller() != null &&
                                item.getProduct().getSeller().getId().equals(seller.getId())
                )
                .map(this::mapToSellerOrderItemResponse)
                .toList();

        BigDecimal sellerTotal = items.stream()
                .map(SellerOrderItemResponse::getSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return new SellerOrderDetailResponse(
                order.getId(),
                order.getCreatedAt(),
                order.getStatus().name(),
                order.getUser().getName(),
                sellerTotal,
                items
        );
    }

    // Map order summary
    private SellerOrderResponse mapToSellerOrderResponse(
            CustomerOrder order,
            Long sellerId
    ) {

        List<OrderItem> sellerItems = order.getItems()
                .stream()
                .filter(item ->
                        item.getProduct().getSeller() != null &&
                                item.getProduct().getSeller().getId().equals(sellerId)
                )
                .toList();

        int totalItems = sellerItems.stream()
                .mapToInt(OrderItem::getQuantity)
                .sum();

        BigDecimal sellerTotal = sellerItems.stream()
                .map(item -> item.getUnitPrice()
                        .multiply(BigDecimal.valueOf(item.getQuantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return new SellerOrderResponse(
                order.getId(),
                order.getCreatedAt(),
                order.getStatus().name(),
                sellerTotal,
                totalItems,
                order.getUser().getName()
        );
    }

    // Map seller order item
    private SellerOrderItemResponse mapToSellerOrderItemResponse(OrderItem item) {

        BigDecimal subtotal = item.getUnitPrice()
                .multiply(BigDecimal.valueOf(item.getQuantity()));

        Product product = item.getProduct();

        return new SellerOrderItemResponse(
                product.getId(),
                product.getName(),
                item.getQuantity(),
                item.getUnitPrice(),
                subtotal
        );
    }

    // Validate seller
    private User getApprovedSeller(String email) {

        User seller = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Seller not found"));

        if (!seller.getRole().name().equals("SELLER") ||
                !seller.getActive()) {
            throw new IllegalStateException(
                    "Only active approved sellers can access orders");
        }

        return seller;
    }
}