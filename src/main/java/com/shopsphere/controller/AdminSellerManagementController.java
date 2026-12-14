package com.shopsphere.controller;

import com.shopsphere.dto.responseDto.AdminSellerResponse;
import com.shopsphere.service.AdminSellerService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/sellers")
public class AdminSellerManagementController {

    private final AdminSellerService sellerService;

    public AdminSellerManagementController(AdminSellerService sellerService) {
        this.sellerService = sellerService;
    }

    // Get all approved sellers
    @GetMapping
    public ResponseEntity<Page<AdminSellerResponse>> getAllSellers(
            Pageable pageable) {

        return ResponseEntity.ok(
                sellerService.getAllSellers(pageable));
    }

    // Get seller by ID
    @GetMapping("/{sellerId}")
    public ResponseEntity<AdminSellerResponse> getSellerById(
            @PathVariable Long sellerId) {

        return ResponseEntity.ok(
                sellerService.getSellerById(sellerId));
    }

    // Search sellers
    @GetMapping("/search")
    public ResponseEntity<Page<AdminSellerResponse>> searchSellers(
            @RequestParam String keyword,
            Pageable pageable) {

        return ResponseEntity.ok(
                sellerService.searchSellers(keyword, pageable));
    }

    // Block or activate seller
    @PatchMapping("/{sellerId}/status")
    public ResponseEntity<AdminSellerResponse> updateSellerStatus(
            @PathVariable Long sellerId,
            @RequestParam Boolean active) {

        return ResponseEntity.ok(
                sellerService.updateSellerStatus(sellerId, active));
    }
}