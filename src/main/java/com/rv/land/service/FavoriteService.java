package com.rv.land.service;

import com.rv.land.model.Favorite;
import com.rv.land.model.Property;
import com.rv.land.model.User;
import com.rv.land.repository.FavoriteRepository;
import com.rv.land.repository.PropertyRepository;
import com.rv.land.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.sql.Timestamp;
import java.util.List;

@Service
public class FavoriteService {
    
    @Autowired
    private FavoriteRepository favoriteRepository;
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private PropertyRepository propertyRepository;
    
    // Add a property to favorites
    public Favorite addToFavorites(Long userId, Long propertyId) {
        User user = userRepository.findById(userId).orElse(null);
        Property property = propertyRepository.findById(propertyId).orElse(null);
        
        if (user == null || property == null) {
            throw new RuntimeException("User or property not found");
        }
        
        // Check if already favorited
        if (favoriteRepository.existsByUserIdAndPropertyId(userId, propertyId)) {
            throw new RuntimeException("Property already in favorites");
        }
        
        Favorite favorite = new Favorite();
        favorite.setUser(user);
        favorite.setProperty(property);
        favorite.setCreatedAt(new Timestamp(System.currentTimeMillis()));
        
        return favoriteRepository.save(favorite);
    }
    
    // Remove a property from favorites
    public void removeFromFavorites(Long userId, Long propertyId) {
        if (!favoriteRepository.existsByUserIdAndPropertyId(userId, propertyId)) {
            throw new RuntimeException("Property not in favorites");
        }
        
        favoriteRepository.deleteByUserIdAndPropertyId(userId, propertyId);
    }
    
    // Get all favorites for a user
    public List<Favorite> getUserFavorites(Long userId) {
        return favoriteRepository.findByUserIdOrderByCreatedAtDesc(userId);
    }
    
    // Check if a property is favorited by a user
    public boolean isFavorited(Long userId, Long propertyId) {
        return favoriteRepository.existsByUserIdAndPropertyId(userId, propertyId);
    }
    
    // Get favorite count for a property
    public long getFavoriteCount(Long propertyId) {
        return favoriteRepository.countByPropertyId(propertyId);
    }
    
    // Toggle favorite status
    public boolean toggleFavorite(Long userId, Long propertyId) {
        System.out.println("[FavoriteService] Toggling favorite for userId=" + userId + ", propertyId=" + propertyId);
        if (favoriteRepository.existsByUserIdAndPropertyId(userId, propertyId)) {
            System.out.println("[FavoriteService] Favorite exists, removing...");
            favoriteRepository.deleteByUserIdAndPropertyId(userId, propertyId);
            System.out.println("[FavoriteService] Removed favorite.");
            return false; // Not favorited anymore
        } else {
            System.out.println("[FavoriteService] Favorite does not exist, adding...");
            addToFavorites(userId, propertyId);
            System.out.println("[FavoriteService] Added favorite.");
            return true; // Now favorited
        }
    }
} 