package com.shopsphere.dto.responseDto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class SellerOrderDetailResponse {

    private Long orderId;
    private LocalDateTime orderDate;
    private String orderStatus;
    private String customerName;
    private BigDecimal orderTotal;

    private List<SellerOrderItemResponse> items;

}