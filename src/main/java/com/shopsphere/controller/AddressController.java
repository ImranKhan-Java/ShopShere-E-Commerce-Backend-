package com.shopsphere.controller;

import com.shopsphere.dto.requestDto.AddressRequest;
import com.shopsphere.dto.responseDto.AddressResponse;
import com.shopsphere.service.AddressService;

import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/addresses")
@SecurityRequirement(name = "bearerAuth")
public class AddressController {

    private final AddressService addressService;

    public AddressController(AddressService addressService) {
        this.addressService = addressService;
    }

    // Add a new address
    @PostMapping
    public ResponseEntity<AddressResponse> addAddress(
            Authentication authentication,
            @Valid @RequestBody AddressRequest request) {

        AddressResponse response = addressService.addAddress(
                authentication.getName(), request);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // Get all customer addresses
    @GetMapping
    public ResponseEntity<List<AddressResponse>> getAllAddresses(
            Authentication authentication) {

        return ResponseEntity.ok(
                addressService.getAllAddresses(authentication.getName()));
    }

    // Get address by ID
    @GetMapping("/{addressId}")
    public ResponseEntity<AddressResponse> getAddress(
            Authentication authentication,
            @PathVariable Long addressId) {

        return ResponseEntity.ok(
                addressService.getAddress(authentication.getName(), addressId));
    }

    // Update address
    @PutMapping("/{addressId}")
    public ResponseEntity<AddressResponse> updateAddress(
            Authentication authentication,
            @PathVariable Long addressId,
            @Valid @RequestBody AddressRequest request) {

        return ResponseEntity.ok(
                addressService.updateAddress(
                        authentication.getName(), addressId, request));
    }

    // Delete address
    @DeleteMapping("/{addressId}")
    public ResponseEntity<Void> deleteAddress(
            Authentication authentication,
            @PathVariable Long addressId) {

        addressService.deleteAddress(authentication.getName(), addressId);

        return ResponseEntity.noContent().build();
    }

    // Set default address
    @PatchMapping("/{addressId}/default")
    public ResponseEntity<AddressResponse> setDefaultAddress(
            Authentication authentication,
            @PathVariable Long addressId) {

        return ResponseEntity.ok(
                addressService.setDefaultAddress(
                        authentication.getName(), addressId));
    }
}