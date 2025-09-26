package com.rv.land.controller;

import com.rv.land.service.FavoriteService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/favorites")
public class FavoriteController {
    
    @Autowired
    private FavoriteService favoriteService;
    
    // Add property to favorites
    @PostMapping("/add")
    public ResponseEntity<String> addToFavorites(@RequestBody Map<String, Object> request) {
        try {
            Long userId = Long.parseLong(request.get("userId").toString());
            Long propertyId = Long.parseLong(request.get("propertyId").toString());
            
            favoriteService.addToFavorites(userId, propertyId);
            return ResponseEntity.ok("Property added to favorites");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
    
    // Remove property from favorites
    @DeleteMapping("/remove")
    public ResponseEntity<String> removeFromFavorites(@RequestParam Long userId, @RequestParam Long propertyId) {
        try {
            favoriteService.removeFromFavorites(userId, propertyId);
            return ResponseEntity.ok("Property removed from favorites");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
    
    // Toggle favorite status
    @PostMapping("/toggle")
    public ResponseEntity<Map<String, Object>> toggleFavorite(@RequestBody Map<String, Object> request) {
        try {
            Long userId = Long.parseLong(request.get("userId").toString());
            Long propertyId = Long.parseLong(request.get("propertyId").toString());

            boolean isFavorited = favoriteService.toggleFavorite(userId, propertyId);
            return ResponseEntity.ok(Map.of(
                "isFavorited", isFavorited,
                "message", isFavorited ? "Property added to favorites" : "Property removed from favorites"
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                "isFavorited", true,
                "message", e.getMessage() != null ? e.getMessage() : "Failed to toggle favorite."
            ));
        }
    }
    
    // Check if property is favorited
    @GetMapping("/check/{userId}/{propertyId}")
    public ResponseEntity<Map<String, Object>> checkFavorite(@PathVariable Long userId, @PathVariable Long propertyId) {
        try {
            boolean isFavorited = favoriteService.isFavorited(userId, propertyId);
            return ResponseEntity.ok(Map.of("isFavorited", isFavorited));
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
    
    // Get favorite count for a property
    @GetMapping("/count/{propertyId}")
    public ResponseEntity<Map<String, Object>> getFavoriteCount(@PathVariable Long propertyId) {
        try {
            long count = favoriteService.getFavoriteCount(propertyId);
            return ResponseEntity.ok(Map.of("count", count));
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
    
    // Get user's favorites
    @GetMapping("/user/{userId}")
    public ResponseEntity<?> getUserFavorites(@PathVariable Long userId) {
        try {
            return ResponseEntity.ok(favoriteService.getUserFavorites(userId));
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
} 