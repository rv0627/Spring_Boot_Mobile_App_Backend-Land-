package com.rv.land.repository;

import com.rv.land.model.Property;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PropertyRepository extends JpaRepository<Property, Long> {
    List<Property> findByPropertyType(String propertyType);
    
    // Find by property type with sorting
    List<Property> findByPropertyType(String propertyType, Sort sort);
    
    // Find all with sorting
    List<Property> findAll(Sort sort);
    
    // Custom query for price-based sorting (handling string prices)
    @Query("SELECT p FROM Property p ORDER BY CAST(REPLACE(p.price, ',', '') AS double) ASC")
    List<Property> findAllOrderByPriceAsc();
    
    @Query("SELECT p FROM Property p ORDER BY CAST(REPLACE(p.price, ',', '') AS double) DESC")
    List<Property> findAllOrderByPriceDesc();
    
    @Query("SELECT p FROM Property p WHERE p.propertyType = ?1 ORDER BY CAST(REPLACE(p.price, ',', '') AS double) ASC")
    List<Property> findByPropertyTypeOrderByPriceAsc(String propertyType);
    
    @Query("SELECT p FROM Property p WHERE p.propertyType = ?1 ORDER BY CAST(REPLACE(p.price, ',', '') AS double) DESC")
    List<Property> findByPropertyTypeOrderByPriceDesc(String propertyType);
    
    // Date-based sorting
    List<Property> findAllByOrderByCreatedAtDesc();
    List<Property> findAllByOrderByCreatedAtAsc();
    List<Property> findByPropertyTypeOrderByCreatedAtDesc(String propertyType);
    List<Property> findByPropertyTypeOrderByCreatedAtAsc(String propertyType);
    
    // Name-based sorting
    List<Property> findAllByOrderByNameAsc();
    List<Property> findAllByOrderByNameDesc();
    List<Property> findByPropertyTypeOrderByNameAsc(String propertyType);
    List<Property> findByPropertyTypeOrderByNameDesc(String propertyType);
    
    // Search methods
    @Query("SELECT p FROM Property p WHERE LOWER(p.name) LIKE LOWER(CONCAT('%', ?1, '%'))")
    List<Property> findByNameContainingIgnoreCase(String searchTerm);
    
    @Query("SELECT p FROM Property p WHERE p.propertyType = ?1 AND LOWER(p.name) LIKE LOWER(CONCAT('%', ?2, '%'))")
    List<Property> findByPropertyTypeAndNameContainingIgnoreCase(String propertyType, String searchTerm);
    
    @Query("SELECT p FROM Property p WHERE LOWER(p.name) LIKE LOWER(CONCAT('%', ?1, '%')) ORDER BY CAST(REPLACE(p.price, ',', '') AS double) ASC")
    List<Property> findByNameContainingIgnoreCaseOrderByPriceAsc(String searchTerm);
    
    @Query("SELECT p FROM Property p WHERE LOWER(p.name) LIKE LOWER(CONCAT('%', ?1, '%')) ORDER BY CAST(REPLACE(p.price, ',', '') AS double) DESC")
    List<Property> findByNameContainingIgnoreCaseOrderByPriceDesc(String searchTerm);
    
    @Query("SELECT p FROM Property p WHERE LOWER(p.name) LIKE LOWER(CONCAT('%', ?1, '%')) ORDER BY p.createdAt ASC")
    List<Property> findByNameContainingIgnoreCaseOrderByCreatedAtAsc(String searchTerm);
    
    @Query("SELECT p FROM Property p WHERE LOWER(p.name) LIKE LOWER(CONCAT('%', ?1, '%')) ORDER BY p.createdAt DESC")
    List<Property> findByNameContainingIgnoreCaseOrderByCreatedAtDesc(String searchTerm);
    
    @Query("SELECT p FROM Property p WHERE LOWER(p.name) LIKE LOWER(CONCAT('%', ?1, '%')) ORDER BY p.name ASC")
    List<Property> findByNameContainingIgnoreCaseOrderByNameAsc(String searchTerm);
    
    @Query("SELECT p FROM Property p WHERE LOWER(p.name) LIKE LOWER(CONCAT('%', ?1, '%')) ORDER BY p.name DESC")
    List<Property> findByNameContainingIgnoreCaseOrderByNameDesc(String searchTerm);
}
