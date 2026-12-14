package com.shopsphere.controller;

import com.shopsphere.dto.requestDto.SellerProfileRequest;
import com.shopsphere.dto.responseDto.SellerProfileResponse;
import com.shopsphere.service.SellerProfileService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/seller/profile")
public class SellerProfileController {

    private final SellerProfileService sellerProfileService;

    public SellerProfileController(
            SellerProfileService sellerProfileService) {

        this.sellerProfileService = sellerProfileService;
    }

    @PostMapping
    public ResponseEntity<SellerProfileResponse> createProfile(
            Authentication authentication,
            @Valid @RequestBody SellerProfileRequest request) {

        SellerProfileResponse response =
                sellerProfileService.createProfile(
                        authentication.getName(), request);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(response);
    }

    @GetMapping
    public ResponseEntity<SellerProfileResponse> getMyProfile(
            Authentication authentication) {

        return ResponseEntity.ok(
                sellerProfileService.getMyProfile(
                        authentication.getName()));
    }

    @PutMapping
    public ResponseEntity<SellerProfileResponse> updateProfile(
            Authentication authentication,
            @Valid @RequestBody SellerProfileRequest request) {

        return ResponseEntity.ok(
                sellerProfileService.updateProfile(
                        authentication.getName(), request));
    }
}