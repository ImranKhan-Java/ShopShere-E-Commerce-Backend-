package com.shopsphere.service;

import com.shopsphere.dto.responseDto.AdminOrderResponse;
import com.shopsphere.dto.responseDto.OrderItemResponse;
import com.shopsphere.entity.CustomerOrder;
import com.shopsphere.entity.OrderItem;
import com.shopsphere.entity.OrderStatus;
import com.shopsphere.entity.Payment;
import com.shopsphere.exception.BadRequestException;
import com.shopsphere.repository.OrderRepository;
import com.shopsphere.repository.PaymentRepository;
import com.shopsphere.exception.ResourceNotFoundException;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AdminOrderService {

    private final OrderRepository orderRepository;
    private final PaymentRepository paymentRepository;

    public AdminOrderService(
            OrderRepository orderRepository,
            PaymentRepository paymentRepository) {

        this.orderRepository = orderRepository;
        this.paymentRepository = paymentRepository;
    }

    @Transactional(readOnly = true)
    public Page<AdminOrderResponse> getAllOrders(Pageable pageable) {

        return orderRepository
                .findAllByOrderByCreatedAtDesc(pageable)
                .map(this::mapToAdminResponse);
    }

    @Transactional(readOnly = true)
    public AdminOrderResponse getOrderById(Long orderId) {

        CustomerOrder order = orderRepository.findById(orderId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Order not found"));

        return mapToAdminResponse(order);
    }

    @Transactional(readOnly = true)
    public Page<AdminOrderResponse> getOrdersByStatus(
            OrderStatus status,
            Pageable pageable) {

        return orderRepository
                .findAllByStatusOrderByCreatedAtDesc(status, pageable)
                .map(this::mapToAdminResponse);
    }

    @Transactional(readOnly = true)
    public Page<AdminOrderResponse> searchOrders(
            String keyword,
            Pageable pageable) {

        if (keyword == null || keyword.isBlank()) {
            throw new BadRequestException("Search keyword cannot be empty");
        }

        return orderRepository
                .searchOrders(keyword.trim(), pageable)
                .map(this::mapToAdminResponse);
    }

    private AdminOrderResponse mapToAdminResponse(CustomerOrder order) {

        AdminOrderResponse response = new AdminOrderResponse();

        response.setOrderId(order.getId());

        response.setCustomerId(order.getUser().getId());
        response.setCustomerName(order.getUser().getName());
        response.setCustomerEmail(order.getUser().getEmail());

        response.setCreatedAt(order.getCreatedAt());
        response.setStatus(order.getStatus());

        response.setSubtotalAmount(order.getSubtotalAmount());
        response.setDiscountAmount(order.getDiscountAmount());
        response.setCouponCode(order.getCouponCode());
        response.setTotalAmount(order.getTotalAmount());

        List<OrderItemResponse> items = order.getItems()
                .stream()
                .map(item -> new OrderItemResponse(
                        item.getProduct().getId(),
                        item.getProduct().getName(),
                        item.getQuantity(),
                        item.getUnitPrice()
                ))
                .collect(Collectors.toList());

        response.setItems(items);
        response.setShippingAddress(order.getShippingAddress());

        paymentRepository.findByOrder_Id(order.getId())
                .ifPresent(payment -> mapPayment(response, payment));

        return response;
    }

    private void mapPayment(
            AdminOrderResponse response,
            Payment payment) {

        response.setPaymentId(payment.getId());
        response.setPaymentMethod(payment.getPaymentMethod());
        response.setPaymentStatus(payment.getPaymentStatus());
        response.setTransactionReference(
                payment.getTransactionReference()
        );
    }
}