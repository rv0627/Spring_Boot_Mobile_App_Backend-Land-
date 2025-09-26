package com.rv.land.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.JsonNode;
import com.rv.land.model.Property;
import com.rv.land.model.PropertyImage;
import com.rv.land.model.User;
import com.rv.land.repository.PropertyRepository;
import com.rv.land.repository.PropertyImageRepository;
import com.rv.land.repository.UserRepository;
import com.rv.land.dto.PropertyWithImagesDto;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class PropertyService {
    @Autowired
    private PropertyRepository propertyRepository;

    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private PropertyImageRepository propertyImageRepository;

    private final String uploadDir = "src/main/resources/static/uploads/";

    public Property saveProperty(String propertyJson, List<MultipartFile> images) throws IOException {
        ObjectMapper mapper = new ObjectMapper();
        
        // Parse JSON to get owner_id separately
        JsonNode jsonNode = mapper.readTree(propertyJson);
        
        // Extract owner_id before removing it
        Long ownerId = null;
        if (jsonNode.has("owner_id")) {
            ownerId = jsonNode.get("owner_id").asLong();
        }
        
        // Remove owner_id from JSON before deserializing to Property
        ((com.fasterxml.jackson.databind.node.ObjectNode) jsonNode).remove("owner_id");
        
        // Deserialize to Property object (without owner_id)
        Property property = mapper.treeToValue(jsonNode, Property.class);
        
        // Set owner if owner_id was present in original JSON
        if (ownerId != null) {
            User owner = userRepository.findById(ownerId).orElse(null);
            property.setOwner(owner);
        }

        // Save the property first to get the ID
        property.setCreatedAt(new Timestamp(System.currentTimeMillis()));
        property.setUpdatedAt(new Timestamp(System.currentTimeMillis()));
        Property savedProperty = propertyRepository.save(property);

        // Handle multiple images
        if (images != null && !images.isEmpty()) {
            File dir = new File(uploadDir);
            if (!dir.exists()) dir.mkdirs();
            
            List<PropertyImage> propertyImages = new ArrayList<>();
            
            for (int i = 0; i < images.size(); i++) {
                MultipartFile image = images.get(i);
                if (image != null && !image.isEmpty()) {
                    String fileName = System.currentTimeMillis() + "_" + i + "_" + image.getOriginalFilename();
                    Path filePath = Paths.get(uploadDir, fileName);
                    Files.write(filePath, image.getBytes());
                    
                    PropertyImage propertyImage = new PropertyImage();
                    propertyImage.setImageUrl("/uploads/" + fileName);
                    propertyImage.setProperty(savedProperty);
                    propertyImage.setDisplayOrder(i);
                    propertyImages.add(propertyImage);
                    
                    // Set the first image as the main imageUrl
                    if (i == 0) {
                        savedProperty.setImageUrl("/uploads/" + fileName);
                    }
                }
            }
            
            // Save all property images
            if (!propertyImages.isEmpty()) {
                propertyImageRepository.saveAll(propertyImages);
                savedProperty.setImages(propertyImages);
            }
        }

        return savedProperty;
    }

    public List<PropertyWithImagesDto> getAllProperties() {
        List<Property> properties = propertyRepository.findAll();
        return properties.stream()
            .map(this::loadPropertyImages)
            .map(PropertyWithImagesDto::new)
            .collect(Collectors.toList());
    }

    public List<PropertyWithImagesDto> getPropertiesByType(String propertyType) {
        List<Property> properties = propertyRepository.findByPropertyType(propertyType);
        return properties.stream()
            .map(this::loadPropertyImages)
            .map(PropertyWithImagesDto::new)
            .collect(Collectors.toList());
    }

    public PropertyWithImagesDto getPropertyById(Long id) {
        Property property = propertyRepository.findById(id).orElse(null);
        if (property != null) {
            property = loadPropertyImages(property);
            return new PropertyWithImagesDto(property);
        }
        return null;
    }
    
    // New methods for ordering
    public List<PropertyWithImagesDto> getAllPropertiesOrdered(String orderBy, String direction) {
        List<Property> properties = getPropertiesWithOrdering(null, orderBy, direction);
        return properties.stream()
            .map(this::loadPropertyImages)
            .map(PropertyWithImagesDto::new)
            .collect(Collectors.toList());
    }
    
    public List<PropertyWithImagesDto> getPropertiesByTypeOrdered(String propertyType, String orderBy, String direction) {
        List<Property> properties = getPropertiesWithOrdering(propertyType, orderBy, direction);
        return properties.stream()
            .map(this::loadPropertyImages)
            .map(PropertyWithImagesDto::new)
            .collect(Collectors.toList());
    }
    
    private List<Property> getPropertiesWithOrdering(String propertyType, String orderBy, String direction) {
        switch (orderBy.toLowerCase()) {
            case "price":
                if ("desc".equalsIgnoreCase(direction)) {
                    return propertyType != null ? 
                        propertyRepository.findByPropertyTypeOrderByPriceDesc(propertyType) :
                        propertyRepository.findAllOrderByPriceDesc();
                } else {
                    return propertyType != null ? 
                        propertyRepository.findByPropertyTypeOrderByPriceAsc(propertyType) :
                        propertyRepository.findAllOrderByPriceAsc();
                }
            case "date":
            case "createdat":
                if ("desc".equalsIgnoreCase(direction)) {
                    return propertyType != null ? 
                        propertyRepository.findByPropertyTypeOrderByCreatedAtDesc(propertyType) :
                        propertyRepository.findAllByOrderByCreatedAtDesc();
                } else {
                    return propertyType != null ? 
                        propertyRepository.findByPropertyTypeOrderByCreatedAtAsc(propertyType) :
                        propertyRepository.findAllByOrderByCreatedAtAsc();
                }
            case "name":
                if ("desc".equalsIgnoreCase(direction)) {
                    return propertyType != null ? 
                        propertyRepository.findByPropertyTypeOrderByNameDesc(propertyType) :
                        propertyRepository.findAllByOrderByNameDesc();
                } else {
                    return propertyType != null ? 
                        propertyRepository.findByPropertyTypeOrderByNameAsc(propertyType) :
                        propertyRepository.findAllByOrderByNameAsc();
                }
            default:
                // Default to date descending (newest first)
                return propertyType != null ? 
                    propertyRepository.findByPropertyTypeOrderByCreatedAtDesc(propertyType) :
                    propertyRepository.findAllByOrderByCreatedAtDesc();
        }
    }
    
    private Property loadPropertyImages(Property property) {
        // Load the images for this property
        List<PropertyImage> images = propertyImageRepository.findByPropertyIdOrderByDisplayOrderAsc(property.getId());
        property.setImages(images);
        return property;
    }
    
    // Search methods
    public List<PropertyWithImagesDto> searchProperties(String searchTerm) {
        List<Property> properties = propertyRepository.findByNameContainingIgnoreCase(searchTerm);
        return properties.stream()
            .map(this::loadPropertyImages)
            .map(PropertyWithImagesDto::new)
            .collect(Collectors.toList());
    }
    
    public List<PropertyWithImagesDto> searchPropertiesByType(String propertyType, String searchTerm) {
        List<Property> properties = propertyRepository.findByPropertyTypeAndNameContainingIgnoreCase(propertyType, searchTerm);
        return properties.stream()
            .map(this::loadPropertyImages)
            .map(PropertyWithImagesDto::new)
            .collect(Collectors.toList());
    }
    
    public List<PropertyWithImagesDto> searchPropertiesOrdered(String searchTerm, String orderBy, String direction) {
        List<Property> properties = getSearchResultsWithOrdering(searchTerm, null, orderBy, direction);
        return properties.stream()
            .map(this::loadPropertyImages)
            .map(PropertyWithImagesDto::new)
            .collect(Collectors.toList());
    }
    
    public List<PropertyWithImagesDto> searchPropertiesByTypeOrdered(String propertyType, String searchTerm, String orderBy, String direction) {
        List<Property> properties = getSearchResultsWithOrdering(searchTerm, propertyType, orderBy, direction);
        return properties.stream()
            .map(this::loadPropertyImages)
            .map(PropertyWithImagesDto::new)
            .collect(Collectors.toList());
    }
    
    private List<Property> getSearchResultsWithOrdering(String searchTerm, String propertyType, String orderBy, String direction) {
        if (searchTerm == null || searchTerm.trim().isEmpty()) {
            // If no search term, fall back to regular methods
            return getPropertiesWithOrdering(propertyType, orderBy, direction);
        }
        
        switch (orderBy.toLowerCase()) {
            case "price":
                if ("desc".equalsIgnoreCase(direction)) {
                    return propertyType != null ? 
                        propertyRepository.findByPropertyTypeAndNameContainingIgnoreCase(propertyType, searchTerm) :
                        propertyRepository.findByNameContainingIgnoreCaseOrderByPriceDesc(searchTerm);
                } else {
                    return propertyType != null ? 
                        propertyRepository.findByPropertyTypeAndNameContainingIgnoreCase(propertyType, searchTerm) :
                        propertyRepository.findByNameContainingIgnoreCaseOrderByPriceAsc(searchTerm);
                }
            case "date":
            case "createdat":
                if ("desc".equalsIgnoreCase(direction)) {
                    return propertyType != null ? 
                        propertyRepository.findByPropertyTypeAndNameContainingIgnoreCase(propertyType, searchTerm) :
                        propertyRepository.findByNameContainingIgnoreCaseOrderByCreatedAtDesc(searchTerm);
                } else {
                    return propertyType != null ? 
                        propertyRepository.findByPropertyTypeAndNameContainingIgnoreCase(propertyType, searchTerm) :
                        propertyRepository.findByNameContainingIgnoreCaseOrderByCreatedAtAsc(searchTerm);
                }
            case "name":
                if ("desc".equalsIgnoreCase(direction)) {
                    return propertyType != null ? 
                        propertyRepository.findByPropertyTypeAndNameContainingIgnoreCase(propertyType, searchTerm) :
                        propertyRepository.findByNameContainingIgnoreCaseOrderByNameDesc(searchTerm);
                } else {
                    return propertyType != null ? 
                        propertyRepository.findByPropertyTypeAndNameContainingIgnoreCase(propertyType, searchTerm) :
                        propertyRepository.findByNameContainingIgnoreCaseOrderByNameAsc(searchTerm);
                }
            default:
                // Default to date descending (newest first)
                return propertyType != null ? 
                    propertyRepository.findByPropertyTypeAndNameContainingIgnoreCase(propertyType, searchTerm) :
                    propertyRepository.findByNameContainingIgnoreCaseOrderByCreatedAtDesc(searchTerm);
        }
    }
}
