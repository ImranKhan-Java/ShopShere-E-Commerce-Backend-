package com.shopsphere.controller;

import com.shopsphere.dto.requestDto.WishlistRequest;
import com.shopsphere.dto.responseDto.WishlistResponse;
import com.shopsphere.service.WishlistService;

import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/wishlist")
@SecurityRequirement(name = "bearerAuth")
public class WishlistController {

    private final WishlistService wishlistService;

    public WishlistController(WishlistService wishlistService) {
        this.wishlistService = wishlistService;
    }

    // ADD PRODUCT TO WISHLIST
    @PostMapping
    public ResponseEntity<WishlistResponse> addToWishlist(
            Authentication authentication,
            @Valid @RequestBody WishlistRequest request) {

        WishlistResponse response = wishlistService.addToWishlist(
                authentication.getName(),
                request
        );

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // GET MY WISHLIST
    @GetMapping
    public ResponseEntity<List<WishlistResponse>> getMyWishlist(
            Authentication authentication) {

        return ResponseEntity.ok(
                wishlistService.getMyWishlist(authentication.getName())
        );
    }

    // REMOVE PRODUCT FROM WISHLIST
    @DeleteMapping("/{productId}")
    public ResponseEntity<Void> removeFromWishlist(
            Authentication authentication,
            @PathVariable Long productId) {

        wishlistService.removeFromWishlist(
                authentication.getName(),
                productId
        );

        return ResponseEntity.noContent().build();
    }
}