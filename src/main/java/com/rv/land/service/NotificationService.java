package com.rv.land.service;

import com.rv.land.model.Notification;
import com.rv.land.model.User;
import com.rv.land.repository.NotificationRepository;
import com.rv.land.repository.UserRepository;
import com.rv.land.dto.NotificationDto;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.sql.Timestamp;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class NotificationService {
    
    @Autowired
    private NotificationRepository notificationRepository;
    
    @Autowired
    private UserRepository userRepository;
    
    // Create a new notification
    public NotificationDto createNotification(Long userId, String type, String title, String message, Long senderId) {
        User user = userRepository.findById(userId).orElse(null);
        User sender = senderId != null ? userRepository.findById(senderId).orElse(null) : null;
        
        if (user == null) {
            throw new RuntimeException("User not found");
        }
        
        Notification notification = new Notification();
        notification.setUser(user);
        notification.setType(type);
        notification.setTitle(title);
        notification.setMessage(message);
        notification.setRead(false);
        notification.setSenderId(senderId);
        notification.setSenderName(sender != null ? sender.getName() : null);
        notification.setCreatedAt(new Timestamp(System.currentTimeMillis()));
        
        Notification savedNotification = notificationRepository.save(notification);
        
        return convertToDto(savedNotification);
    }
    
    // Get all notifications for a user
    public List<NotificationDto> getNotificationsForUser(Long userId) {
        List<Notification> notifications = notificationRepository.findByUserIdOrderByCreatedAtDesc(userId);
        return notifications.stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }
    
    // Get unread notifications for a user
    public List<NotificationDto> getUnreadNotificationsForUser(Long userId) {
        List<Notification> notifications = notificationRepository.findByUserIdAndIsReadFalseOrderByCreatedAtDesc(userId);
        return notifications.stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }
    
    // Mark notification as read
    public NotificationDto markAsRead(Long notificationId) {
        Notification notification = notificationRepository.findById(notificationId).orElse(null);
        if (notification == null) {
            throw new RuntimeException("Notification not found");
        }
        
        notification.setRead(true);
        Notification savedNotification = notificationRepository.save(notification);
        
        return convertToDto(savedNotification);
    }
    
    // Mark all notifications as read for a user
    public void markAllAsRead(Long userId) {
        List<Notification> unreadNotifications = notificationRepository.findByUserIdAndIsReadFalse(userId);
        for (Notification notification : unreadNotifications) {
            notification.setRead(true);
        }
        notificationRepository.saveAll(unreadNotifications);
    }
    
    // Create message notification
    public NotificationDto createMessageNotification(Long receiverId, Long senderId, String messageText) {
        User sender = userRepository.findById(senderId).orElse(null);
        if (sender == null) {
            throw new RuntimeException("Sender not found");
        }
        
        return createNotification(
            receiverId,
            "MESSAGE",
            "New Message",
            messageText,
            senderId
        );
    }
    
    // Convert Notification entity to NotificationDto
    private NotificationDto convertToDto(Notification notification) {
        return new NotificationDto(
            notification.getId(),
            notification.getUser().getId(),
            notification.getType(),
            notification.getTitle(),
            notification.getMessage(),
            notification.getRead(),
            notification.getCreatedAt(),
            notification.getSenderId(),
            notification.getSenderName()
        );
    }
}
