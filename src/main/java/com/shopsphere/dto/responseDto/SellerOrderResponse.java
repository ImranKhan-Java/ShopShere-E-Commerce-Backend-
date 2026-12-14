package com.shopsphere.dto.responseDto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class SellerOrderResponse {

    private Long orderId;
    private LocalDateTime orderDate;
    private String orderStatus;
    private BigDecimal totalAmount;
    private Integer totalItems;
    private String customerName;

}