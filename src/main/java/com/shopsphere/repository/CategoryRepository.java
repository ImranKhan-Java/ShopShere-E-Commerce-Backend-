package com.shopsphere.repository;

import com.shopsphere.entity.Category;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.Optional;

public interface CategoryRepository extends JpaRepository<Category, Long> {

    boolean existsByName(String name);

    boolean existsByNameIgnoreCase(String name);

    Page<Category> findAll(Pageable pageable);

    Page<Category> findByNameContainingIgnoreCase(
            String name, Pageable pageable);

    Optional<Category> findById(Long id);
}