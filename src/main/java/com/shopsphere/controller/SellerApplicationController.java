package com.shopsphere.controller;

import com.shopsphere.dto.responseDto.SellerApplicationResponse;
import com.shopsphere.service.SellerApplicationService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/seller/applications")
public class SellerApplicationController {

    private final SellerApplicationService applicationService;

    public SellerApplicationController(
            SellerApplicationService applicationService) {
        this.applicationService = applicationService;
    }

    @PostMapping
    public ResponseEntity<SellerApplicationResponse> applyForSeller(
            Authentication authentication) {

        SellerApplicationResponse response =
                applicationService.applyForSeller(
                        authentication.getName());


        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/me")
    public ResponseEntity<SellerApplicationResponse> getMyApplication(
            Authentication authentication) {

        return ResponseEntity.ok(
                applicationService.getMyApplication(
                        authentication.getName()));
    }
}