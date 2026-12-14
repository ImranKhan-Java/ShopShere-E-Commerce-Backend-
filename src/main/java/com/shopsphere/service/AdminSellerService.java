package com.shopsphere.service;

import com.shopsphere.dto.responseDto.AdminSellerResponse;
import com.shopsphere.entity.Role;
import com.shopsphere.entity.User;
import com.shopsphere.exception.ResourceNotFoundException;
import com.shopsphere.repository.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AdminSellerService {

    private final UserRepository userRepository;

    public AdminSellerService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Transactional(readOnly = true)
    public Page<AdminSellerResponse> getAllSellers(Pageable pageable) {

        return userRepository.findAllByRole(Role.SELLER, pageable)
                .map(this::mapToResponse);
    }

    @Transactional(readOnly = true)
    public AdminSellerResponse getSellerById(Long sellerId) {

        User seller = getSeller(sellerId);

        return mapToResponse(seller);
    }

    @Transactional(readOnly = true)
    public Page<AdminSellerResponse> searchSellers(
            String keyword, Pageable pageable) {

        return userRepository.searchCustomers(
                Role.SELLER, keyword, pageable
        ).map(this::mapToResponse);
    }

    @Transactional
    public AdminSellerResponse updateSellerStatus(
            Long sellerId, Boolean active) {

        User seller = getSeller(sellerId);

        seller.setActive(active);

        return mapToResponse(seller);
    }

    private User getSeller(Long sellerId) {

        User seller = userRepository.findById(sellerId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Seller not found"));

        if (seller.getRole() != Role.SELLER) {
            throw new ResourceNotFoundException("Seller not found");
        }

        return seller;
    }

    private AdminSellerResponse mapToResponse(User seller) {

        return new AdminSellerResponse(
                seller.getId(),
                seller.getName(),
                seller.getEmail(),
                seller.getRole(),
                seller.getActive()
        );
    }
}