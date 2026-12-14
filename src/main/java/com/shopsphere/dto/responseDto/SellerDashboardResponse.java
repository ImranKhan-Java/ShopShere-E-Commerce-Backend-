package com.shopsphere.dto.responseDto;

import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class SellerDashboardResponse {

    private long totalProducts;
    private long approvedProducts;
    private long pendingProducts;
    private long rejectedProducts;

    private long totalOrders;
    private BigDecimal totalSales;

    private long pendingOrders;
    private long processingOrders;
    private long shippedItems;
    private long deliveredItems;
}