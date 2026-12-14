package com.shopsphere.service;

import com.shopsphere.dto.requestDto.SellerProfileRequest;
import com.shopsphere.dto.responseDto.SellerProfileResponse;
import com.shopsphere.entity.Role;
import com.shopsphere.entity.SellerProfile;
import com.shopsphere.entity.User;
import com.shopsphere.exception.BadRequestException;
import com.shopsphere.exception.ConflictException;
import com.shopsphere.exception.ResourceNotFoundException;
import com.shopsphere.repository.SellerProfileRepository;
import com.shopsphere.repository.UserRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class SellerProfileService {

    private final SellerProfileRepository sellerProfileRepository;
    private final UserRepository userRepository;

    public SellerProfileService(
            SellerProfileRepository sellerProfileRepository,
            UserRepository userRepository) {

        this.sellerProfileRepository = sellerProfileRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public SellerProfileResponse createProfile(
            String email,
            SellerProfileRequest request) {

        User user = getApprovedSeller(email);

        if (sellerProfileRepository.existsByUser_Id(user.getId())) {
            throw new ConflictException("Seller profile already exists");
        }

        SellerProfile profile = new SellerProfile();

        profile.setUser(user);
        updateProfileFields(profile, request);

        SellerProfile savedProfile =
                sellerProfileRepository.save(profile);

        return mapToResponse(savedProfile);
    }

    @Transactional(readOnly = true)
    public SellerProfileResponse getMyProfile(String email) {

        User user = getApprovedSeller(email);

        SellerProfile profile = sellerProfileRepository
                .findByUser_Id(user.getId())
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Seller profile not found"));

        return mapToResponse(profile);
    }

    @Transactional
    public SellerProfileResponse updateProfile(
            String email,
            SellerProfileRequest request) {

        User user = getApprovedSeller(email);

        SellerProfile profile = sellerProfileRepository
                .findByUser_Id(user.getId())
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Seller profile not found"));

        updateProfileFields(profile, request);

        SellerProfile updatedProfile =
                sellerProfileRepository.save(profile);

        return mapToResponse(updatedProfile);
    }

    private User getApprovedSeller(String email) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new ResourceNotFoundException("User not found"));

        if (user.getRole() != Role.SELLER) {
            throw new BadRequestException(
                    "Only approved sellers can manage seller profiles");
        }

        if (!Boolean.TRUE.equals(user.getActive())) {
            throw new BadRequestException(
                    "Your seller account is inactive");
        }

        return user;
    }

    private void updateProfileFields(
            SellerProfile profile,
            SellerProfileRequest request) {

        profile.setBusinessName(request.getBusinessName());
        profile.setPhone(request.getPhone());
        profile.setAddressLine1(request.getAddressLine1());
        profile.setAddressLine2(request.getAddressLine2());
        profile.setCity(request.getCity());
        profile.setState(request.getState());
        profile.setPostalCode(request.getPostalCode());
        profile.setCountry(request.getCountry());
        profile.setDescription(request.getDescription());
    }

    private SellerProfileResponse mapToResponse(
            SellerProfile profile) {

        SellerProfileResponse response =
                new SellerProfileResponse();

        response.setProfileId(profile.getId());

        response.setSellerId(profile.getUser().getId());
        response.setSellerName(profile.getUser().getName());
        response.setEmail(profile.getUser().getEmail());

        response.setBusinessName(profile.getBusinessName());
        response.setPhone(profile.getPhone());

        response.setAddressLine1(profile.getAddressLine1());
        response.setAddressLine2(profile.getAddressLine2());

        response.setCity(profile.getCity());
        response.setState(profile.getState());
        response.setPostalCode(profile.getPostalCode());
        response.setCountry(profile.getCountry());

        response.setDescription(profile.getDescription());

        response.setCreatedAt(profile.getCreatedAt());
        response.setUpdatedAt(profile.getUpdatedAt());

        return response;
    }
}