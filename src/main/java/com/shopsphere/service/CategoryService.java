package com.shopsphere.service;

import com.shopsphere.entity.Category;
import com.shopsphere.exception.ConflictException;
import com.shopsphere.exception.ResourceNotFoundException;
import com.shopsphere.repository.CategoryRepository;
import com.shopsphere.repository.ProductRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

@Service
public class CategoryService {

    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;

    public CategoryService(CategoryRepository categoryRepository,
                           ProductRepository productRepository) {
        this.categoryRepository = categoryRepository;
        this.productRepository = productRepository;
    }

    // CREATE CATEGORY
    public Category addCategory(Category category) {

        if (categoryRepository.existsByName(category.getName())) {
            throw new ConflictException("Category already exists");
        }

        return categoryRepository.save(category);
    }

    // GET ALL CATEGORIES
    public List<Category> getAllCategories() {
        return categoryRepository.findAll();
    }

    // GET CATEGORY BY ID
    public Category getCategoryById(Long id) {
        return categoryRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Category not found"));
    }

    // UPDATE CATEGORY
    public Category updateCategory(Long id, Category updatedCategory) {

        Category category = getCategoryById(id);

        if (!category.getName().equalsIgnoreCase(updatedCategory.getName())
                && categoryRepository.existsByName(updatedCategory.getName())) {
            throw new ConflictException("Category already exists");
        }

        category.setName(updatedCategory.getName());
        category.setDescription(updatedCategory.getDescription());

        return categoryRepository.save(category);
    }

    // DELETE CATEGORY
    @Transactional
    public void deleteCategory(Long id) {

        Category category = getCategoryById(id);

        if (productRepository.existsByCategory_Id(id)) {
            throw new ConflictException(
                    "Cannot delete category because products are assigned to it");
        }

        categoryRepository.delete(category);
    }

    // GET ALL CATEGORIES WITH PAGINATION
    public Page<Category> getAllCategories(Pageable pageable) {
        return categoryRepository.findAll(pageable);
    }

    // SEARCH CATEGORIES
    public Page<Category> searchCategories(
            String keyword, Pageable pageable) {

        return categoryRepository.findByNameContainingIgnoreCase(
                keyword, pageable);
    }
}