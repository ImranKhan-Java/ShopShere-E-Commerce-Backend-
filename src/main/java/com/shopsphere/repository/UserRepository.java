package com.shopsphere.repository;

import com.shopsphere.entity.Role;
import com.shopsphere.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByEmail(String email);

    boolean existsByEmail(String email);

    long countByRole(Role role);

    Page<User> findAllByRole(Role role, Pageable pageable);

    @Query("""
        SELECT u FROM User u
        WHERE u.role = :role
        AND (
            LOWER(u.name) LIKE LOWER(CONCAT('%', :keyword, '%'))
            OR LOWER(u.email) LIKE LOWER(CONCAT('%', :keyword, '%'))
        )
        """)
    Page<User> searchCustomers(
            @Param("role") Role role,
            @Param("keyword") String keyword,
            Pageable pageable
    );
}