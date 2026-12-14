package com.shopsphere.service;

import com.shopsphere.entity.FulfillmentStatus;
import com.shopsphere.entity.OrderItem;
import com.shopsphere.entity.User;
import com.shopsphere.exception.ResourceNotFoundException;
import com.shopsphere.repository.OrderItemRepository;
import com.shopsphere.repository.UserRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class SellerFulfillmentService {

    private final OrderItemRepository orderItemRepository;
    private final UserRepository userRepository;

    public SellerFulfillmentService(
            OrderItemRepository orderItemRepository,
            UserRepository userRepository) {

        this.orderItemRepository = orderItemRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public OrderItem updateFulfillmentStatus(
            String sellerEmail,
            Long orderItemId,
            FulfillmentStatus newStatus) {

        User seller = userRepository.findByEmail(sellerEmail)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Seller not found"));

        if (!seller.getActive()) {
            throw new IllegalStateException("Seller account is inactive");
        }

        OrderItem orderItem = orderItemRepository
                .findByIdAndProduct_Seller_Id(orderItemId, seller.getId())
                .orElseThrow(() ->
                        new ResourceNotFoundException("Order item not found"));

        FulfillmentStatus currentStatus = orderItem.getFulfillmentStatus();

        if (currentStatus == FulfillmentStatus.CANCELLED
                || currentStatus == FulfillmentStatus.DELIVERED) {

            throw new IllegalStateException(
                    "Fulfillment cannot be updated from " + currentStatus);
        }

        boolean validTransition =
                (currentStatus == FulfillmentStatus.PENDING
                        && newStatus == FulfillmentStatus.PROCESSING)
                        ||
                        (currentStatus == FulfillmentStatus.PROCESSING
                                && newStatus == FulfillmentStatus.SHIPPED)
                        ||
                        (currentStatus == FulfillmentStatus.SHIPPED
                                && newStatus == FulfillmentStatus.DELIVERED);

        if (!validTransition) {
            throw new IllegalStateException(
                    "Invalid fulfillment status transition: "
                            + currentStatus + " -> " + newStatus);
        }

        orderItem.setFulfillmentStatus(newStatus);

        return orderItem;
    }
}