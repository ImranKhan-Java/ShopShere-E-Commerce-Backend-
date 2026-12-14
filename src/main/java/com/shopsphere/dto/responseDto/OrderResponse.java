package com.shopsphere.dto.responseDto;

import com.shopsphere.entity.OrderStatus;
import com.shopsphere.entity.ShippingAddressSnapshot;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
public class OrderResponse {

    private Long orderId;
    private LocalDateTime createdAt;
    private OrderStatus status;

    private BigDecimal subtotalAmount;
    private BigDecimal discountAmount;
    private String couponCode;
    private BigDecimal totalAmount;

    private List<OrderItemResponse> items;
    private ShippingAddressSnapshot shippingAddress;

    public OrderResponse(
            Long orderId,
            LocalDateTime createdAt,
            OrderStatus status,
            BigDecimal subtotalAmount,
            BigDecimal discountAmount,
            String couponCode,
            BigDecimal totalAmount,
            List<OrderItemResponse> items,
            ShippingAddressSnapshot shippingAddress) {

        this.orderId = orderId;
        this.createdAt = createdAt;
        this.status = status;
        this.subtotalAmount = subtotalAmount;
        this.discountAmount = discountAmount;
        this.couponCode = couponCode;
        this.totalAmount = totalAmount;
        this.items = items;
        this.shippingAddress = shippingAddress;
    }
}