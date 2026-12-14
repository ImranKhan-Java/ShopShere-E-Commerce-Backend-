package com.shopsphere.controller;

import com.shopsphere.dto.responseDto.SellerDashboardResponse;
import com.shopsphere.service.SellerDashboardService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.security.Principal;

@RestController
@RequestMapping("/api/seller/dashboard")
public class SellerDashboardController {

    private final SellerDashboardService sellerDashboardService;

    public SellerDashboardController(SellerDashboardService sellerDashboardService) {
        this.sellerDashboardService = sellerDashboardService;
    }

    @GetMapping
    public ResponseEntity<SellerDashboardResponse> getDashboard(Principal principal) {

        return ResponseEntity.ok(
                sellerDashboardService.getDashboard(principal.getName())
        );
    }
}