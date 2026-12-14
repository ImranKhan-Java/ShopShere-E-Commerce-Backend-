package com.shopsphere.service;

import com.shopsphere.dto.responseDto.AdminPaymentResponse;
import com.shopsphere.entity.Payment;
import com.shopsphere.entity.PaymentStatus;
import com.shopsphere.exception.BadRequestException;
import com.shopsphere.exception.ResourceNotFoundException;
import com.shopsphere.repository.PaymentRepository;
import com.shopsphere.entity.CustomerOrder;
import com.shopsphere.entity.OrderItem;
import com.shopsphere.entity.OrderStatus;
import com.shopsphere.entity.Product;
import com.shopsphere.repository.OrderRepository;
import com.shopsphere.repository.ProductRepository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AdminPaymentService {

    private final PaymentRepository paymentRepository;
    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;

    public AdminPaymentService(
            PaymentRepository paymentRepository,
            OrderRepository orderRepository,
            ProductRepository productRepository) {

        this.paymentRepository = paymentRepository;
        this.orderRepository = orderRepository;
        this.productRepository = productRepository;
    }

    @Transactional(readOnly = true)
    public Page<AdminPaymentResponse> getAllPayments(Pageable pageable) {

        return paymentRepository
                .findAllByOrderByCreatedAtDesc(pageable)
                .map(this::mapToResponse);
    }

    @Transactional(readOnly = true)
    public AdminPaymentResponse getPaymentById(Long paymentId) {

        Payment payment = paymentRepository.findById(paymentId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Payment not found"));

        return mapToResponse(payment);
    }

    @Transactional(readOnly = true)
    public Page<AdminPaymentResponse> getPaymentsByStatus(
            PaymentStatus status,
            Pageable pageable) {

        return paymentRepository
                .findAllByPaymentStatusOrderByCreatedAtDesc(status, pageable)
                .map(this::mapToResponse);
    }

    @Transactional(readOnly = true)
    public Page<AdminPaymentResponse> searchPayments(
            String keyword,
            Pageable pageable) {

        if (keyword == null || keyword.isBlank()) {
            throw new BadRequestException("Search keyword cannot be empty");
        }

        return paymentRepository
                .searchPayments(keyword.trim(), pageable)
                .map(this::mapToResponse);
    }

    @Transactional
    public AdminPaymentResponse refundPayment(Long paymentId) {

        // Find payment to get its associated order ID
        Payment existingPayment = paymentRepository.findById(paymentId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Payment not found"));

        Long orderId = existingPayment.getOrder().getId();

        // Lock the order first
        CustomerOrder order = orderRepository.findByIdForUpdate(orderId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Order not found"));

        // Lock the payment
        Payment payment = paymentRepository.findByOrderIdForUpdate(orderId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Payment not found"));

        if (!payment.getId().equals(paymentId)) {
            throw new ResourceNotFoundException("Payment not found");
        }

        // Only successful payments can be refunded
        if (payment.getPaymentStatus() != PaymentStatus.SUCCESS) {
            throw new BadRequestException(
                    "Only successful payments can be refunded");
        }

        // Only pending or confirmed orders can be cancelled
        if (order.getStatus() != OrderStatus.PENDING
                && order.getStatus() != OrderStatus.CONFIRMED) {

            throw new BadRequestException(
                    "Only pending or confirmed orders can be refunded");
        }

        // Restore product stock
        for (OrderItem item : order.getItems()) {

            Product product = productRepository
                    .findByIdForUpdate(item.getProduct().getId())
                    .orElseThrow(() ->
                            new ResourceNotFoundException("Product not found"));

            product.setStock(product.getStock() + item.getQuantity());

            productRepository.save(product);
        }

        // Update payment and order status
        payment.setPaymentStatus(PaymentStatus.REFUNDED);
        order.setStatus(OrderStatus.CANCELLED);

        paymentRepository.save(payment);
        orderRepository.save(order);

        return mapToResponse(payment);
    }

    private AdminPaymentResponse mapToResponse(Payment payment) {

        AdminPaymentResponse response = new AdminPaymentResponse();

        response.setPaymentId(payment.getId());

        response.setOrderId(payment.getOrder().getId());

        response.setCustomerId(payment.getOrder().getUser().getId());
        response.setCustomerName(payment.getOrder().getUser().getName());
        response.setCustomerEmail(payment.getOrder().getUser().getEmail());

        response.setAmount(payment.getAmount());

        response.setPaymentMethod(payment.getPaymentMethod());
        response.setPaymentStatus(payment.getPaymentStatus());

        response.setTransactionReference(
                payment.getTransactionReference()
        );

        response.setCreatedAt(payment.getCreatedAt());
        response.setUpdatedAt(payment.getUpdatedAt());

        return response;
    }
}