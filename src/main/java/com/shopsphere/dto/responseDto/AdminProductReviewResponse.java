package com.shopsphere.dto.responseDto;

public class AdminProductReviewResponse {

    private Long id;
    private String name;
    private String description;
    private Double price;
    private Integer stock;
    private String imageUrl;
    private Boolean active;
    private String approvalStatus;

    private Long sellerId;
    private String sellerName;
    private String sellerEmail;

    private Long categoryId;
    private String categoryName;

    public AdminProductReviewResponse() {
    }

    public AdminProductReviewResponse(
            Long id,
            String name,
            String description,
            Double price,
            Integer stock,
            String imageUrl,
            Boolean active,
            String approvalStatus,
            Long sellerId,
            String sellerName,
            String sellerEmail,
            Long categoryId,
            String categoryName
    ) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.price = price;
        this.stock = stock;
        this.imageUrl = imageUrl;
        this.active = active;
        this.approvalStatus = approvalStatus;
        this.sellerId = sellerId;
        this.sellerName = sellerName;
        this.sellerEmail = sellerEmail;
        this.categoryId = categoryId;
        this.categoryName = categoryName;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public Double getPrice() {
        return price;
    }

    public Integer getStock() {
        return stock;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public Boolean getActive() {
        return active;
    }

    public String getApprovalStatus() {
        return approvalStatus;
    }

    public Long getSellerId() {
        return sellerId;
    }

    public String getSellerName() {
        return sellerName;
    }

    public String getSellerEmail() {
        return sellerEmail;
    }

    public Long getCategoryId() {
        return categoryId;
    }

    public String getCategoryName() {
        return categoryName;
    }
}