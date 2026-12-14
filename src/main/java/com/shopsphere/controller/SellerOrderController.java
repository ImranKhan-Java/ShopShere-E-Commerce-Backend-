package com.shopsphere.controller;

import com.shopsphere.dto.responseDto.SellerOrderDetailResponse;
import com.shopsphere.dto.responseDto.SellerOrderResponse;
import com.shopsphere.service.SellerOrderService;
import com.shopsphere.entity.OrderStatus;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.security.Principal;

@RestController
@RequestMapping("/api/seller/orders")
public class SellerOrderController {

    private final SellerOrderService sellerOrderService;

    public SellerOrderController(SellerOrderService sellerOrderService) {
        this.sellerOrderService = sellerOrderService;
    }

    // Get all orders containing this seller's products
    @GetMapping
    public ResponseEntity<Page<SellerOrderResponse>> getSellerOrders(
            Principal principal,
            @RequestParam(required = false) OrderStatus status,
            @PageableDefault(size = 10, sort = "createdAt") Pageable pageable) {

        return ResponseEntity.ok(
                sellerOrderService.getSellerOrders(
                        principal.getName(),
                        status,
                        pageable
                )
        );
    }

    // Get a specific order containing this seller's products
    @GetMapping("/{orderId}")
    public ResponseEntity<SellerOrderDetailResponse> getSellerOrderDetails(
            Principal principal,
            @PathVariable Long orderId) {

        return ResponseEntity.ok(
                sellerOrderService.getSellerOrderDetails(
                        principal.getName(),
                        orderId
                )
        );
    }
}