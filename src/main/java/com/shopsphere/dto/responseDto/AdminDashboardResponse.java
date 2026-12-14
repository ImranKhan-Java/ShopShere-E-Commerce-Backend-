package com.shopsphere.dto.responseDto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AdminDashboardResponse {

    private Long totalCustomers;
    private Long totalSellers;
    private Long totalProducts;
    private Long totalOrders;
    private Long pendingOrders;
    private Double totalRevenue;
}