package com.rv.land.repository;

import com.rv.land.model.PropertyImage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PropertyImageRepository extends JpaRepository<PropertyImage, Long> {
    List<PropertyImage> findByPropertyIdOrderByDisplayOrderAsc(Long propertyId);
    void deleteByPropertyId(Long propertyId);
} 