package com.shopsphere.controller;

import com.shopsphere.dto.requestDto.CheckoutRequest;
import com.shopsphere.dto.responseDto.OrderResponse;
import com.shopsphere.service.OrderService;

import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/orders")
@SecurityRequirement(name = "bearerAuth")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    // Checkout
    @PostMapping("/checkout")
    public ResponseEntity<OrderResponse> checkout(
            Authentication authentication,
            @Valid @RequestBody CheckoutRequest request) {

        OrderResponse response =
                orderService.checkout(authentication.getName(), request);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // Get customer order history
    @GetMapping
    public List<OrderResponse> getOrderHistory(
            Authentication authentication) {

        return orderService.getOrderHistory(authentication.getName());
    }

    // Get individual order
    @GetMapping("/{orderId}")
    public OrderResponse getOrderById(
            @PathVariable Long orderId,
            Authentication authentication) {

        return orderService.getOrderById(
                authentication.getName(),
                orderId
        );
    }
}