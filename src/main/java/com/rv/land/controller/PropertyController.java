package com.rv.land.controller;

import com.rv.land.model.Property;
import com.rv.land.service.PropertyService;
import com.rv.land.dto.PropertyWithImagesDto;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;
import java.net.MalformedURLException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

@RestController
@RequestMapping("/api/properties")
public class PropertyController {
    @Autowired
    private PropertyService propertyService;

    private final String uploadDir = System.getProperty("user.dir") + "/src/main/resources/static/uploads/";

    @PostMapping("/upload")
    public ResponseEntity<?> uploadProperty(
            @RequestParam("property") String propertyJson,
            @RequestParam(value = "images", required = false) List<MultipartFile> images
    ) {
        try {
            Property property = propertyService.saveProperty(propertyJson, images);
            return ResponseEntity.ok(property);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @GetMapping
    public ResponseEntity<List<PropertyWithImagesDto>> getAllProperties() {
        List<PropertyWithImagesDto> properties = propertyService.getAllProperties();
        return ResponseEntity.ok(properties);
    }

    @GetMapping("/ordered")
    public ResponseEntity<List<PropertyWithImagesDto>> getAllPropertiesOrdered(
            @RequestParam(defaultValue = "date") String orderBy,
            @RequestParam(defaultValue = "desc") String direction
    ) {
        List<PropertyWithImagesDto> properties = propertyService.getAllPropertiesOrdered(orderBy, direction);
        return ResponseEntity.ok(properties);
    }

    @GetMapping("/{id}")
    public ResponseEntity<PropertyWithImagesDto> getPropertyById(@PathVariable Long id) {
        PropertyWithImagesDto property = propertyService.getPropertyById(id);
        if (property != null) {
            return ResponseEntity.ok(property);
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    @GetMapping("/type/{propertyType}")
    public ResponseEntity<List<PropertyWithImagesDto>> getPropertiesByType(@PathVariable String propertyType) {
        List<PropertyWithImagesDto> properties = propertyService.getPropertiesByType(propertyType);
        return ResponseEntity.ok(properties);
    }

    @GetMapping("/type/{propertyType}/ordered")
    public ResponseEntity<List<PropertyWithImagesDto>> getPropertiesByTypeOrdered(
            @PathVariable String propertyType,
            @RequestParam(defaultValue = "date") String orderBy,
            @RequestParam(defaultValue = "desc") String direction
    ) {
        List<PropertyWithImagesDto> properties = propertyService.getPropertiesByTypeOrdered(propertyType, orderBy, direction);
        return ResponseEntity.ok(properties);
    }

    // Search endpoints
    @GetMapping("/search")
    public ResponseEntity<List<PropertyWithImagesDto>> searchProperties(
            @RequestParam String query,
            @RequestParam(defaultValue = "date") String orderBy,
            @RequestParam(defaultValue = "desc") String direction
    ) {
        List<PropertyWithImagesDto> properties = propertyService.searchPropertiesOrdered(query, orderBy, direction);
        return ResponseEntity.ok(properties);
    }

    @GetMapping("/search/{propertyType}")
    public ResponseEntity<List<PropertyWithImagesDto>> searchPropertiesByType(
            @PathVariable String propertyType,
            @RequestParam String query,
            @RequestParam(defaultValue = "date") String orderBy,
            @RequestParam(defaultValue = "desc") String direction
    ) {
        List<PropertyWithImagesDto> properties = propertyService.searchPropertiesByTypeOrdered(propertyType, query, orderBy, direction);
        return ResponseEntity.ok(properties);
    }

    @GetMapping("/images/{filename:.+}")
    public ResponseEntity<Resource> getImage(@PathVariable String filename) {
        try {
            Path filePath = Paths.get(uploadDir).resolve(filename).normalize();
            Resource resource = new UrlResource(filePath.toUri());
            
            if (resource.exists() && resource.isReadable()) {
                return ResponseEntity.ok()
                    .contentType(MediaType.IMAGE_JPEG)
                    .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + resource.getFilename() + "\"")
                    .body(resource);
            } else {
                return ResponseEntity.notFound().build();
            }
        } catch (MalformedURLException e) {
            return ResponseEntity.badRequest().build();
        }
    }
}
