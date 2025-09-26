package com.rv.land.dto;

import com.rv.land.model.Property;
import com.rv.land.model.PropertyImage;
import com.rv.land.model.User;

import java.sql.Timestamp;
import java.util.List;
import java.util.stream.Collectors;

public class PropertyWithImagesDto {
    private Long id;
    private String name;
    private String propertyType;
    private String description;
    private String price;
    private String location;
    private String area;
    private Integer bedrooms;
    private Integer bathrooms;
    private String imageUrl;
    private Double latitude;
    private Double longitude;
    private User owner;
    private Timestamp createdAt;
    private Timestamp updatedAt;
    private List<PropertyImageDto> images;

    public PropertyWithImagesDto(Property property) {
        this.id = property.getId();
        this.name = property.getName();
        this.propertyType = property.getPropertyType();
        this.description = property.getDescription();
        this.price = property.getPrice();
        this.location = property.getLocation();
        this.area = property.getArea();
        this.bedrooms = property.getBedrooms();
        this.bathrooms = property.getBathrooms();
        this.imageUrl = property.getImageUrl();
        this.latitude = property.getLatitude();
        this.longitude = property.getLongitude();
        this.owner = property.getOwner();
        this.createdAt = property.getCreatedAt();
        this.updatedAt = property.getUpdatedAt();
        
        if (property.getImages() != null) {
            this.images = property.getImages().stream()
                .map(PropertyImageDto::new)
                .collect(Collectors.toList());
        }
    }

    // Getters and setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getPropertyType() { return propertyType; }
    public void setPropertyType(String propertyType) { this.propertyType = propertyType; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getPrice() { return price; }
    public void setPrice(String price) { this.price = price; }

    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }

    public String getArea() { return area; }
    public void setArea(String area) { this.area = area; }

    public Integer getBedrooms() { return bedrooms; }
    public void setBedrooms(Integer bedrooms) { this.bedrooms = bedrooms; }

    public Integer getBathrooms() { return bathrooms; }
    public void setBathrooms(Integer bathrooms) { this.bathrooms = bathrooms; }

    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }

    public Double getLatitude() { return latitude; }
    public void setLatitude(Double latitude) { this.latitude = latitude; }

    public Double getLongitude() { return longitude; }
    public void setLongitude(Double longitude) { this.longitude = longitude; }

    public User getOwner() { return owner; }
    public void setOwner(User owner) { this.owner = owner; }

    public Timestamp getCreatedAt() { return createdAt; }
    public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }

    public Timestamp getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Timestamp updatedAt) { this.updatedAt = updatedAt; }

    public List<PropertyImageDto> getImages() { return images; }
    public void setImages(List<PropertyImageDto> images) { this.images = images; }
} 