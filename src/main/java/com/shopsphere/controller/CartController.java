package com.shopsphere.controller;

import com.shopsphere.dto.requestDto.AddToCartRequest;
import com.shopsphere.dto.responseDto.CartResponse;
import com.shopsphere.service.CartService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/cart")
@SecurityRequirement(name = "bearerAuth")
public class CartController {

    private final CartService cartService;

    public CartController(CartService cartService) {
        this.cartService = cartService;
    }

    // ADD PRODUCT
    @PostMapping("/items")
    public ResponseEntity<CartResponse> addToCart(
            @Valid @RequestBody AddToCartRequest request,
            Authentication authentication) {

        CartResponse response = cartService.addToCart(
                authentication.getName(),
                request.getProductId(),
                request.getQuantity()
        );

        return ResponseEntity.ok(response);
    }

    // VIEW CART
    @GetMapping
    public ResponseEntity<CartResponse> getCart(
            Authentication authentication) {

        return ResponseEntity.ok(
                cartService.getCart(authentication.getName())
        );
    }

    // UPDATE QUANTITY
    @PutMapping("/items/{productId}")
    public ResponseEntity<CartResponse> updateQuantity(
            @PathVariable Long productId,
            @RequestBody AddToCartRequest request,
            Authentication authentication) {

        CartResponse response = cartService.updateQuantity(
                authentication.getName(),
                productId,
                request.getQuantity()
        );

        return ResponseEntity.ok(response);
    }

    // REMOVE PRODUCT
    @DeleteMapping("/items/{productId}")
    public ResponseEntity<CartResponse> removeFromCart(
            @PathVariable Long productId,
            Authentication authentication) {

        return ResponseEntity.ok(
                cartService.removeFromCart(
                        authentication.getName(),
                        productId
                )
        );
    }
}