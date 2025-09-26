package com.rv.land.dto;

import com.rv.land.model.PropertyImage;

public class PropertyImageDto {
    private Long id;
    private String imageUrl;
    private Integer displayOrder;

    public PropertyImageDto(PropertyImage propertyImage) {
        this.id = propertyImage.getId();
        this.imageUrl = propertyImage.getImageUrl();
        this.displayOrder = propertyImage.getDisplayOrder();
    }

    // Getters and setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }

    public Integer getDisplayOrder() { return displayOrder; }
    public void setDisplayOrder(Integer displayOrder) { this.displayOrder = displayOrder; }
} 