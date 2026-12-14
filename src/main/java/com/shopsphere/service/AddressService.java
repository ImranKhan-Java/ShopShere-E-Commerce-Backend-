package com.shopsphere.service;

import com.shopsphere.dto.requestDto.AddressRequest;
import com.shopsphere.dto.responseDto.AddressResponse;
import com.shopsphere.entity.Address;
import com.shopsphere.entity.User;
import com.shopsphere.exception.ResourceNotFoundException;
import com.shopsphere.repository.AddressRepository;
import com.shopsphere.repository.UserRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class AddressService {

    private final AddressRepository addressRepository;
    private final UserRepository userRepository;

    public AddressService(AddressRepository addressRepository,
                          UserRepository userRepository) {
        this.addressRepository = addressRepository;
        this.userRepository = userRepository;
    }

    // Add a new address
    @Transactional
    public AddressResponse addAddress(String email, AddressRequest request) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        if (request.isDefaultAddress()) {
            removeExistingDefault(user.getId());
        }

        Address address = new Address();

        address.setUser(user);
        address.setRecipientName(request.getRecipientName());
        address.setPhone(request.getPhone());
        address.setAddressLine1(request.getAddressLine1());
        address.setAddressLine2(request.getAddressLine2());
        address.setCity(request.getCity());
        address.setState(request.getState());
        address.setPostalCode(request.getPostalCode());
        address.setCountry(request.getCountry());
        address.setDefaultAddress(request.isDefaultAddress());

        Address savedAddress = addressRepository.save(address);

        return mapToResponse(savedAddress);
    }

    // Get all addresses of a customer
    @Transactional(readOnly = true)
    public List<AddressResponse> getAllAddresses(String email) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        return addressRepository.findAllByUser_Id(user.getId())
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // Get a particular address
    @Transactional(readOnly = true)
    public AddressResponse getAddress(String email, Long addressId) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        Address address = addressRepository
                .findByIdAndUser_Id(addressId, user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Address not found"));

        return mapToResponse(address);
    }

    // Update an address
    @Transactional
    public AddressResponse updateAddress(String email,
                                         Long addressId,
                                         AddressRequest request) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        Address address = addressRepository
                .findByIdAndUser_Id(addressId, user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Address not found"));

        if (request.isDefaultAddress()) {
            removeExistingDefault(user.getId());
        }

        address.setRecipientName(request.getRecipientName());
        address.setPhone(request.getPhone());
        address.setAddressLine1(request.getAddressLine1());
        address.setAddressLine2(request.getAddressLine2());
        address.setCity(request.getCity());
        address.setState(request.getState());
        address.setPostalCode(request.getPostalCode());
        address.setCountry(request.getCountry());
        address.setDefaultAddress(request.isDefaultAddress());

        Address updatedAddress = addressRepository.save(address);

        return mapToResponse(updatedAddress);
    }

    // Delete an address
    @Transactional
    public void deleteAddress(String email, Long addressId) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        Address address = addressRepository
                .findByIdAndUser_Id(addressId, user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Address not found"));

        addressRepository.delete(address);
    }

    // Make an address the default address
    @Transactional
    public AddressResponse setDefaultAddress(String email, Long addressId) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        Address address = addressRepository
                .findByIdAndUser_Id(addressId, user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Address not found"));

        removeExistingDefault(user.getId());

        address.setDefaultAddress(true);

        return mapToResponse(addressRepository.save(address));
    }

    // Remove the previous default address
    private void removeExistingDefault(Long userId) {

        addressRepository.findByUser_IdAndDefaultAddressTrue(userId)
                .ifPresent(address -> {
                    address.setDefaultAddress(false);
                    addressRepository.save(address);
                });
    }

    // Convert Entity into Response DTO
    private AddressResponse mapToResponse(Address address) {

        return new AddressResponse(
                address.getId(),
                address.getRecipientName(),
                address.getPhone(),
                address.getAddressLine1(),
                address.getAddressLine2(),
                address.getCity(),
                address.getState(),
                address.getPostalCode(),
                address.getCountry(),
                address.isDefaultAddress()
        );
    }
}