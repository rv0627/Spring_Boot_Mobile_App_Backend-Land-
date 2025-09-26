package com.rv.land.repository;

import com.rv.land.model.Favorite;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Repository
public interface FavoriteRepository extends JpaRepository<Favorite, Long> {
    
    // Find all favorites for a user
    List<Favorite> findByUserIdOrderByCreatedAtDesc(Long userId);
    
    // Find if a property is favorited by a user
    Optional<Favorite> findByUserIdAndPropertyId(Long userId, Long propertyId);
    
    // Check if a property is favorited by a user
    boolean existsByUserIdAndPropertyId(Long userId, Long propertyId);
    
    // Count favorites for a property
    long countByPropertyId(Long propertyId);
    
    @Modifying
    @Transactional
    @Query("DELETE FROM Favorite f WHERE f.user.id = :userId AND f.property.id = :propertyId")
    void deleteByUserIdAndPropertyId(@Param("userId") Long userId, @Param("propertyId") Long propertyId);
} 