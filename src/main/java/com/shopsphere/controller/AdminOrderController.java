package com.shopsphere.controller;

import com.shopsphere.dto.requestDto.OrderStatusUpdateRequest;
import com.shopsphere.dto.responseDto.AdminOrderResponse;
import com.shopsphere.dto.responseDto.OrderResponse;
import com.shopsphere.entity.OrderStatus;
import com.shopsphere.service.AdminOrderService;
import com.shopsphere.service.OrderService;

import jakarta.validation.Valid;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/orders")
public class AdminOrderController {

    private final OrderService orderService;
    private final AdminOrderService adminOrderService;

    public AdminOrderController(
            OrderService orderService,
            AdminOrderService adminOrderService) {

        this.orderService = orderService;
        this.adminOrderService = adminOrderService;
    }

    // View all customer orders with pagination
    @GetMapping
    public ResponseEntity<Page<AdminOrderResponse>> getAllOrders(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        Pageable pageable = PageRequest.of(page, size);

        return ResponseEntity.ok(
                adminOrderService.getAllOrders(pageable)
        );
    }

    // View individual order details
    @GetMapping("/{orderId}")
    public ResponseEntity<AdminOrderResponse> getOrderById(
            @PathVariable Long orderId) {

        return ResponseEntity.ok(
                adminOrderService.getOrderById(orderId)
        );
    }

    // Update order status
    @PatchMapping("/{orderId}/status")
    public ResponseEntity<OrderResponse> updateOrderStatus(
            @PathVariable Long orderId,
            @Valid @RequestBody OrderStatusUpdateRequest request) {

        return ResponseEntity.ok(
                orderService.updateOrderStatus(
                        orderId,
                        request.getStatus()
                )
        );
    }

    // Filter orders by status
    @GetMapping("/status/{status}")
    public ResponseEntity<Page<AdminOrderResponse>> getOrdersByStatus(
            @PathVariable OrderStatus status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        Pageable pageable = PageRequest.of(page, size);

        return ResponseEntity.ok(
                adminOrderService.getOrdersByStatus(status, pageable)
        );
    }

    // Search orders by customer name or email
    @GetMapping("/search")
    public ResponseEntity<Page<AdminOrderResponse>> searchOrders(
            @RequestParam String keyword,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        Pageable pageable = PageRequest.of(page, size);

        return ResponseEntity.ok(
                adminOrderService.searchOrders(keyword, pageable)
        );
    }
}