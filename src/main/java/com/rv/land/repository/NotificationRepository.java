package com.rv.land.repository;

import com.rv.land.model.Notification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface NotificationRepository extends JpaRepository<Notification, Long> {
    
    // Find all notifications for a user, ordered by creation date (newest first)
    List<Notification> findByUserIdOrderByCreatedAtDesc(Long userId);
    
    // Find unread notifications for a user, ordered by creation date (newest first)
    List<Notification> findByUserIdAndIsReadFalseOrderByCreatedAtDesc(Long userId);
    
    // Find all unread notifications for a user
    List<Notification> findByUserIdAndIsReadFalse(Long userId);
    
    // Count unread notifications for a user
    long countByUserIdAndIsReadFalse(Long userId);
}
