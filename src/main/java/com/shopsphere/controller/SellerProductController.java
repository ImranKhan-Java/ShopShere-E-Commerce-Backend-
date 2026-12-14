package com.shopsphere.controller;

import com.shopsphere.dto.requestDto.SellerProductRequest;
import com.shopsphere.entity.Product;
import com.shopsphere.service.SellerProductService;

import jakarta.validation.Valid;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;

@RestController
@RequestMapping("/api/seller/products")
@SecurityRequirement(name = "bearerAuth")
public class SellerProductController {

    private final SellerProductService sellerProductService;

    public SellerProductController(
            SellerProductService sellerProductService) {

        this.sellerProductService = sellerProductService;
    }

    @PostMapping
    public ResponseEntity<Product> createProduct(
            Authentication authentication,
            @Valid @RequestBody SellerProductRequest request) {

        Product response = sellerProductService.createProduct(
                authentication.getName(), request);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(response);
    }

    @GetMapping
    public ResponseEntity<Page<Product>> getMyProducts(
            Authentication authentication,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        Page<Product> response = sellerProductService.getMyProducts(
                authentication.getName(),
                PageRequest.of(page, size));

        return ResponseEntity.ok(response);
    }

    @GetMapping("/{productId}")
    public ResponseEntity<Product> getMyProductById(
            Authentication authentication,
            @PathVariable Long productId) {

        return ResponseEntity.ok(
                sellerProductService.getMyProductById(
                        authentication.getName(), productId));
    }

    @PutMapping("/{productId}")
    public ResponseEntity<Product> updateMyProduct(
            Authentication authentication,
            @PathVariable Long productId,
            @Valid @RequestBody SellerProductRequest request) {

        return ResponseEntity.ok(
                sellerProductService.updateMyProduct(
                        authentication.getName(), productId, request));
    }

    @DeleteMapping("/{productId}")
    public ResponseEntity<Void> deleteMyProduct(
            Authentication authentication,
            @PathVariable Long productId) {

        sellerProductService.deleteMyProduct(
                authentication.getName(), productId);

        return ResponseEntity.noContent().build();
    }
}