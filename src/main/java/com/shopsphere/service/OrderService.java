package com.shopsphere.service;

import com.shopsphere.dto.requestDto.CheckoutRequest;
import com.shopsphere.dto.responseDto.OrderItemResponse;
import com.shopsphere.dto.responseDto.OrderResponse;
import com.shopsphere.entity.*;
import com.shopsphere.exception.BadRequestException;
import com.shopsphere.exception.ResourceNotFoundException;
import com.shopsphere.dto.responseDto.CouponDiscountResponse;

import com.shopsphere.repository.*;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import com.shopsphere.exception.ConflictException;

@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final CartRepository cartRepository;
    private final CartItemRepository cartItemRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;
    private final AddressRepository addressRepository;
    private final CouponService couponService;
    private final NotificationService notificationService;
    private final PaymentRepository paymentRepository;

    public OrderService(
            OrderRepository orderRepository,
            CartRepository cartRepository,
            CartItemRepository cartItemRepository,
            ProductRepository productRepository,
            UserRepository userRepository,
            AddressRepository addressRepository,
            CouponService couponService,
            NotificationService notificationService,
            PaymentRepository paymentRepository) {

        this.orderRepository = orderRepository;
        this.cartRepository = cartRepository;
        this.cartItemRepository = cartItemRepository;
        this.productRepository = productRepository;
        this.userRepository = userRepository;
        this.addressRepository = addressRepository;
        this.couponService = couponService;
        this.notificationService = notificationService;
        this.paymentRepository = paymentRepository;
    }

    @Transactional
    public OrderResponse checkout(String email, CheckoutRequest request) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        Address address = addressRepository
                .findByIdAndUser_Id(request.getAddressId(), user.getId())
                .orElseThrow(() ->
                        new ResourceNotFoundException("Address not found"));

        Cart cart = cartRepository.findByUser_Id(user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Cart not found"));
        List<CartItem> cartItems =
                cartItemRepository.findAllByCart_Id(cart.getId());

        if (cartItems.isEmpty()) {
            throw new BadRequestException("Cart is empty");
        }

        CustomerOrder order = new CustomerOrder();

        ShippingAddressSnapshot snapshot = new ShippingAddressSnapshot();

        snapshot.setRecipientName(address.getRecipientName());
        snapshot.setPhone(address.getPhone());
        snapshot.setAddressLine1(address.getAddressLine1());
        snapshot.setAddressLine2(address.getAddressLine2());
        snapshot.setCity(address.getCity());
        snapshot.setState(address.getState());
        snapshot.setPostalCode(address.getPostalCode());
        snapshot.setCountry(address.getCountry());

        order.setShippingAddress(snapshot);

        order.setUser(user);
        order.setCreatedAt(LocalDateTime.now());
        order.setStatus(OrderStatus.PENDING);

        BigDecimal totalAmount = BigDecimal.ZERO;

        List<OrderItemResponse> responseItems = new ArrayList<>();

        for (CartItem cartItem : cartItems) {

            Product product = productRepository.findByIdForUpdate(
                    cartItem.getProduct().getId()
            ).orElseThrow(() ->
                    new ResourceNotFoundException("Product not found")
            );

            Integer quantity = cartItem.getQuantity();

            if (quantity == null || quantity <= 0) {
                throw new BadRequestException("Invalid product quantity");
            }

            if (product.getStock() == null ||
                    product.getStock() < quantity) {
                throw new BadRequestException(
                        "Insufficient stock for " + product.getName()
                );
            }

            if (product.getPrice() == null ||
                    product.getPrice() <= 0) {
                throw new BadRequestException(
                        "Invalid price for " + product.getName()
                );
            }

            BigDecimal unitPrice =
                    BigDecimal.valueOf(product.getPrice());

            BigDecimal subtotal =
                    unitPrice.multiply(BigDecimal.valueOf(quantity));

            // Create order item
            OrderItem orderItem = new OrderItem();

            orderItem.setOrder(order);
            orderItem.setProduct(product);
            orderItem.setQuantity(quantity);
            orderItem.setUnitPrice(unitPrice);

            order.getItems().add(orderItem);

            totalAmount = totalAmount.add(subtotal);

            // Reduce available product stock
            product.setStock(product.getStock() - quantity);

            productRepository.save(product);

            responseItems.add(
                    new OrderItemResponse(
                            product.getId(),
                            product.getName(),
                            quantity,
                            unitPrice
                    )
            );
        }

// Original order amount
        order.setSubtotalAmount(totalAmount);

// Default discount when no coupon is applied
        BigDecimal discountAmount = BigDecimal.ZERO;
        BigDecimal finalAmount = totalAmount;
        String appliedCouponCode = null;

// Apply coupon if customer provided one
        if (request.getCouponCode() != null
                && !request.getCouponCode().isBlank()) {

            CouponDiscountResponse couponResponse =
                    couponService.applyCouponForCheckout(
                            request.getCouponCode(),
                            totalAmount,
                            user
                    );

            discountAmount = couponResponse.getDiscountAmount();
            finalAmount = couponResponse.getFinalAmount();
            appliedCouponCode = couponResponse.getCouponCode();
        }

// Save discount information
        order.setDiscountAmount(discountAmount);
        order.setCouponCode(appliedCouponCode);
        order.setTotalAmount(finalAmount);

        CustomerOrder savedOrder = orderRepository.save(order);

        notificationService.createNotification(
                user.getId(),
                "Order Confirmed",
                "Your order #" + savedOrder.getId()
                        + " has been placed successfully. Total amount: ₹"
                        + savedOrder.getTotalAmount(),
                NotificationType.ORDER
        );

        // Clear the cart after successful checkout
        cartItemRepository.deleteAll(cartItems);

        return new OrderResponse(
                savedOrder.getId(),
                savedOrder.getCreatedAt(),
                savedOrder.getStatus(),
                savedOrder.getSubtotalAmount(),
                savedOrder.getDiscountAmount(),
                savedOrder.getCouponCode(),
                savedOrder.getTotalAmount(),
                responseItems,
                savedOrder.getShippingAddress()
        );    }

    @Transactional(readOnly = true)
    public List<OrderResponse> getOrderHistory(String email) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        return orderRepository
                .findAllByUser_IdOrderByCreatedAtDesc(user.getId())
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public OrderResponse getOrderById(String email, Long orderId) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        CustomerOrder order = orderRepository
                .findByIdAndUser_Id(orderId, user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Order not found"));
        return mapToResponse(order);
    }

    @Transactional(readOnly = true)
    public List<OrderResponse> getAllOrders() {

        return orderRepository.findAllByOrderByCreatedAtDesc()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Transactional
    public OrderResponse updateOrderStatus(
            Long orderId,
            OrderStatus newStatus) {

        // Lock the order to prevent concurrent updates
        CustomerOrder order = orderRepository.findByIdForUpdate(orderId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Order not found"));

        if (newStatus == null) {
            throw new BadRequestException("Order status cannot be null");
        }

        OrderStatus currentStatus = order.getStatus();

        // Validate status transition
        boolean validTransition = switch (currentStatus) {
            case PENDING ->
                    newStatus == OrderStatus.CONFIRMED ||
                            newStatus == OrderStatus.CANCELLED;

            case CONFIRMED ->
                    newStatus == OrderStatus.SHIPPED ||
                            newStatus == OrderStatus.CANCELLED;

            case SHIPPED ->
                    newStatus == OrderStatus.DELIVERED;

            case DELIVERED, CANCELLED -> false;
        };

        if (!validTransition) {
            throw new BadRequestException(
                    "Invalid order status transition: "
                            + currentStatus + " -> " + newStatus
            );
        }

        // Handle cancellation
        if (newStatus == OrderStatus.CANCELLED) {

            // Check payment before cancelling
            paymentRepository.findByOrderIdForUpdate(orderId)
                    .ifPresent(payment -> {

                        if (payment.getPaymentStatus() == PaymentStatus.SUCCESS) {
                            throw new BadRequestException(
                                    "Cannot cancel a successfully paid order. "
                                            + "Process a refund first."
                            );
                        }
                    });

            // Restore product stock
            for (OrderItem item : order.getItems()) {

                Product product = productRepository
                        .findByIdForUpdate(item.getProduct().getId())
                        .orElseThrow(() ->
                                new ResourceNotFoundException("Product not found"));

                product.setStock(
                        product.getStock() + item.getQuantity()
                );

                productRepository.save(product);
            }
        }

        order.setStatus(newStatus);

        CustomerOrder updatedOrder = orderRepository.save(order);

        return mapToResponse(updatedOrder);
    }



    private OrderResponse mapToResponse(CustomerOrder order) {

        List<OrderItemResponse> items = order.getItems()
                .stream()
                .map(item -> new OrderItemResponse(
                        item.getProduct().getId(),
                        item.getProduct().getName(),
                        item.getQuantity(),
                        item.getUnitPrice()
                ))
                .toList();

        return new OrderResponse(
                order.getId(),
                order.getCreatedAt(),
                order.getStatus(),
                order.getSubtotalAmount(),
                order.getDiscountAmount(),
                order.getCouponCode(),
                order.getTotalAmount(),
                items,
                order.getShippingAddress()
        );
    }
}