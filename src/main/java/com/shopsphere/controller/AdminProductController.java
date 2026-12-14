package com.shopsphere.controller;

import com.shopsphere.entity.Product;
import com.shopsphere.service.AdminProductService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import com.shopsphere.dto.responseDto.AdminProductReviewResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;

@RestController
@RequestMapping("/api/admin/products")
@SecurityRequirement(name = "bearerAuth")
public class AdminProductController {

    private final AdminProductService adminProductService;

    public AdminProductController(AdminProductService adminProductService) {
        this.adminProductService = adminProductService;
    }

    // GET ALL PRODUCTS
    @GetMapping
    public ResponseEntity<Page<Product>> getAllProducts(Pageable pageable) {
        return ResponseEntity.ok(
                adminProductService.getAllProducts(pageable));
    }

    // GET PRODUCT BY ID
    @GetMapping("/{productId}")
    public ResponseEntity<Product> getProductById(
            @PathVariable Long productId) {

        return ResponseEntity.ok(
                adminProductService.getProductById(productId));
    }

    // SEARCH PRODUCTS
    @GetMapping("/search")
    public ResponseEntity<Page<Product>> searchProducts(
            @RequestParam String keyword,
            Pageable pageable) {

        return ResponseEntity.ok(
                adminProductService.searchProducts(keyword, pageable));
    }

    // UPDATE PRODUCT
    @PutMapping("/{productId}")
    public ResponseEntity<Product> updateProduct(
            @PathVariable Long productId,
            @org.springframework.web.bind.annotation.RequestBody Product product) {

        return ResponseEntity.ok(
                adminProductService.updateProduct(productId, product));
    }

    // ACTIVATE / DEACTIVATE PRODUCT
    @PatchMapping("/{productId}/status")
    public ResponseEntity<Product> updateProductStatus(
            @PathVariable Long productId,
            @RequestParam Boolean active) {

        return ResponseEntity.ok(
                adminProductService.updateProductStatus(productId, active));
    }

    // DELETE PRODUCT
    @DeleteMapping("/{productId}")
    public ResponseEntity<Void> deleteProduct(
            @PathVariable Long productId) {

        adminProductService.deleteProduct(productId);

        return ResponseEntity.noContent().build();
    }

    @GetMapping("/pending")
    public ResponseEntity<Page<AdminProductReviewResponse>> getPendingProducts(
            @PageableDefault(size = 10, sort = "id", direction = Sort.Direction.DESC)
            Pageable pageable) {

        return ResponseEntity.ok(adminProductService.getPendingProducts(pageable));
    }


    @PatchMapping("/{productId}/approve")
    public ResponseEntity<AdminProductReviewResponse> approveProduct(
            @PathVariable Long productId) {

        return ResponseEntity.ok(adminProductService.approveProduct(productId));
    }


    @PatchMapping("/{productId}/reject")
    public ResponseEntity<AdminProductReviewResponse> rejectProduct(
            @PathVariable Long productId) {

        return ResponseEntity.ok(adminProductService.rejectProduct(productId));
    }
}