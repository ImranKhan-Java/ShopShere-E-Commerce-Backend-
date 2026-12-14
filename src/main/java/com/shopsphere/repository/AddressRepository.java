package com.shopsphere.repository;

import com.shopsphere.entity.Address;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface AddressRepository extends JpaRepository<Address, Long> {

    List<Address> findAllByUser_Id(Long userId);

    Optional<Address> findByIdAndUser_Id(Long addressId, Long userId);

    Optional<Address> findByUser_IdAndDefaultAddressTrue(Long userId);

    boolean existsByUser_Id(Long userId);

    void deleteAllByUser_Id(Long userId);
}