package com.shopsphere.service;

import com.shopsphere.dto.requestDto.PaymentRequest;
import com.shopsphere.dto.responseDto.PaymentResponse;
import com.shopsphere.entity.CustomerOrder;
import com.shopsphere.entity.OrderStatus;
import com.shopsphere.entity.Payment;
import com.shopsphere.entity.PaymentMethod;
import com.shopsphere.entity.PaymentStatus;
import com.shopsphere.entity.User;
import com.shopsphere.exception.BadRequestException;
import com.shopsphere.exception.ConflictException;
import com.shopsphere.exception.ResourceNotFoundException;
import com.shopsphere.repository.OrderRepository;
import com.shopsphere.repository.PaymentRepository;
import com.shopsphere.repository.UserRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final OrderRepository orderRepository;
    private final UserRepository userRepository;

    public PaymentService(
            PaymentRepository paymentRepository,
            OrderRepository orderRepository,
            UserRepository userRepository) {

        this.paymentRepository = paymentRepository;
        this.orderRepository = orderRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public PaymentResponse initiatePayment(String email, PaymentRequest request) {

        // Find the customer
        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new ResourceNotFoundException("User not found"));

        // Find the order belonging to this customer
        CustomerOrder order = orderRepository
                .findByIdAndUser_IdForUpdate(request.getOrderId(), user.getId())
                .orElseThrow(() ->
                        new ResourceNotFoundException("Order not found"));

        // Prevent duplicate payments
        if (paymentRepository.existsByOrder_Id(order.getId())) {
            throw new ConflictException(
                    "Payment already exists for this order");
        }

        // Prevent payment for cancelled orders
        if (order.getStatus() == OrderStatus.CANCELLED) {
            throw new BadRequestException(
                    "Payment cannot be initiated for a cancelled order");
        }

        Payment payment = new Payment();

        payment.setOrder(order);
        payment.setAmount(order.getTotalAmount());
        payment.setPaymentMethod(request.getPaymentMethod());

        // Handle payment method
        if (request.getPaymentMethod() == PaymentMethod.COD) {

            payment.setPaymentStatus(PaymentStatus.PENDING);

        } else {

            // Simulated online payment
            if (Boolean.TRUE.equals(request.getSimulateFailure())) {

                payment.setPaymentStatus(PaymentStatus.FAILED);
                payment.setTransactionReference(null);

            } else {

                payment.setPaymentStatus(PaymentStatus.SUCCESS);

                payment.setTransactionReference(
                        "DEMO-TXN-" + UUID.randomUUID()
                                .toString()
                                .substring(0, 8)
                                .toUpperCase()
                );
                // Confirm the order after successful online payment
                order.setStatus(OrderStatus.CONFIRMED);
            }
        }

        Payment savedPayment = paymentRepository.save(payment);

        return mapToResponse(savedPayment);
    }

    @Transactional(readOnly = true)
    public PaymentResponse getPaymentByOrder(Long orderId, String email) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new ResourceNotFoundException("User not found"));

        // Verify that the order belongs to this customer
        orderRepository.findByIdAndUser_Id(orderId, user.getId())
                .orElseThrow(() ->
                        new ResourceNotFoundException("Order not found"));

        Payment payment = paymentRepository.findByOrder_Id(orderId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Payment not found"));

        return mapToResponse(payment);
    }

    @Transactional
    public PaymentResponse markCodPaymentCollected(Long paymentId) {

        Payment payment = paymentRepository.findById(paymentId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Payment not found"));

        if (payment.getPaymentMethod() != PaymentMethod.COD) {
            throw new BadRequestException(
                    "Only COD payments can be marked as collected");
        }

        if (payment.getPaymentStatus() != PaymentStatus.PENDING) {
            throw new BadRequestException(
                    "Payment is not in PENDING status");
        }

        payment.setPaymentStatus(PaymentStatus.SUCCESS);

        Payment updatedPayment = paymentRepository.save(payment);

        return mapToResponse(updatedPayment);
    }


    private PaymentResponse mapToResponse(Payment payment) {

        return new PaymentResponse(
                payment.getId(),
                payment.getOrder().getId(),
                payment.getAmount(),
                payment.getPaymentMethod(),
                payment.getPaymentStatus(),
                payment.getTransactionReference(),
                payment.getCreatedAt()
        );
    }
}