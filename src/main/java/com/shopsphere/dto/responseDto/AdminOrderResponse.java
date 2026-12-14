package com.shopsphere.dto.responseDto;

import com.shopsphere.entity.OrderStatus;
import com.shopsphere.entity.PaymentMethod;
import com.shopsphere.entity.PaymentStatus;
import com.shopsphere.entity.ShippingAddressSnapshot;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

@Getter
@Setter
@NoArgsConstructor
public class AdminOrderResponse {

    private Long orderId;

    private Long customerId;
    private String customerName;
    private String customerEmail;

    private LocalDateTime createdAt;
    private OrderStatus status;

    private BigDecimal subtotalAmount;
    private BigDecimal discountAmount;
    private String couponCode;
    private BigDecimal totalAmount;

    private List<OrderItemResponse> items;

    private ShippingAddressSnapshot shippingAddress;

    private Long paymentId;
    private PaymentMethod paymentMethod;
    private PaymentStatus paymentStatus;
    private String transactionReference;

}