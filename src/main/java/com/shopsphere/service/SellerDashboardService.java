package com.shopsphere.service;

import com.shopsphere.dto.responseDto.SellerDashboardResponse;
import com.shopsphere.entity.FulfillmentStatus;
import com.shopsphere.entity.OrderStatus;
import com.shopsphere.entity.ProductApprovalStatus;
import com.shopsphere.entity.User;
import com.shopsphere.exception.ResourceNotFoundException;
import com.shopsphere.repository.OrderItemRepository;
import com.shopsphere.repository.ProductRepository;
import com.shopsphere.repository.UserRepository;

import java.math.BigDecimal;

import org.springframework.stereotype.Service;

@Service
public class SellerDashboardService {

    private final ProductRepository productRepository;
    private final OrderItemRepository orderItemRepository;
    private final UserRepository userRepository;

    public SellerDashboardService(
            ProductRepository productRepository,
            OrderItemRepository orderItemRepository,
            UserRepository userRepository) {

        this.productRepository = productRepository;
        this.orderItemRepository = orderItemRepository;
        this.userRepository = userRepository;
    }

    public SellerDashboardResponse getDashboard(String sellerEmail) {

        User seller = userRepository.findByEmail(sellerEmail)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Seller not found"));

        if (!seller.getActive()) {
            throw new IllegalStateException("Seller account is inactive");
        }

        Long sellerId = seller.getId();

        long totalProducts = productRepository.countBySeller_Id(sellerId);

        long approvedProducts = productRepository
                .countBySeller_IdAndApprovalStatus(
                        sellerId,
                        ProductApprovalStatus.APPROVED);

        long pendingProducts = productRepository
                .countBySeller_IdAndApprovalStatus(
                        sellerId,
                        ProductApprovalStatus.PENDING);

        long rejectedProducts = productRepository
                .countBySeller_IdAndApprovalStatus(
                        sellerId,
                        ProductApprovalStatus.REJECTED);

        long totalOrders = orderItemRepository
                .countDistinctOrdersBySellerId(sellerId);

        BigDecimal totalSales = orderItemRepository
                .calculateSellerSales(sellerId, OrderStatus.CANCELLED);

        long pendingOrders = orderItemRepository
                .countByProduct_Seller_IdAndFulfillmentStatus(
                        sellerId,
                        FulfillmentStatus.PENDING);

        long processingOrders = orderItemRepository
                .countByProduct_Seller_IdAndFulfillmentStatus(
                        sellerId,
                        FulfillmentStatus.PROCESSING);

        long shippedItems = orderItemRepository
                .countByProduct_Seller_IdAndFulfillmentStatus(
                        sellerId,
                        FulfillmentStatus.SHIPPED);

        long deliveredItems = orderItemRepository
                .countByProduct_Seller_IdAndFulfillmentStatus(
                        sellerId,
                        FulfillmentStatus.DELIVERED);

        return new SellerDashboardResponse(
                totalProducts,
                approvedProducts,
                pendingProducts,
                rejectedProducts,
                totalOrders,
                totalSales,
                pendingOrders,
                processingOrders,
                shippedItems,
                deliveredItems
        );
    }
}