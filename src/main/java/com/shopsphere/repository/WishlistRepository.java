package com.shopsphere.repository;

import com.shopsphere.entity.Wishlist;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface WishlistRepository extends JpaRepository<Wishlist, Long> {

    boolean existsByUser_IdAndProduct_Id(Long userId, Long productId);

    Optional<Wishlist> findByUser_IdAndProduct_Id(Long userId, Long productId);

    List<Wishlist> findAllByUser_Id(Long userId);
}