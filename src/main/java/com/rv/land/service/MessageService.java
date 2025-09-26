package com.rv.land.service;

import com.rv.land.model.Message;
import com.rv.land.model.User;
import com.rv.land.repository.MessageRepository;
import com.rv.land.repository.UserRepository;
import com.rv.land.dto.MessageDto;
import com.rv.land.service.NotificationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.sql.Timestamp;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class MessageService {
    
    @Autowired
    private MessageRepository messageRepository;
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private NotificationService notificationService;
    
    // Send a message
    public MessageDto sendMessage(Long senderId, Long receiverId, String text) {
        User sender = userRepository.findById(senderId).orElse(null);
        User receiver = userRepository.findById(receiverId).orElse(null);
        
        if (sender == null || receiver == null) {
            throw new RuntimeException("Sender or receiver not found");
        }
        
        Message message = new Message();
        message.setSender(sender);
        message.setReceiver(receiver);
        message.setText(text);
        message.setCreatedAt(new Timestamp(System.currentTimeMillis()));
        
        Message savedMessage = messageRepository.save(message);
        
        // Create notification for the receiver
        try {
            notificationService.createMessageNotification(receiverId, senderId, text);
        } catch (Exception e) {
            // Log error but don't fail the message sending
            System.err.println("Failed to create notification: " + e.getMessage());
        }
        
        return convertToDto(savedMessage);
    }
    
    // Get messages between two users
    public List<MessageDto> getMessagesBetweenUsers(Long userId1, Long userId2) {
        List<Message> messages = messageRepository.findMessagesBetweenUsers(userId1, userId2);
        return messages.stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }
    
    // Get recent conversations for a user
    public List<MessageDto> getRecentMessagesForUser(Long userId) {
        List<Message> messages = messageRepository.findRecentMessagesForUser(userId);
        return messages.stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }
    
    // Get unread messages for a user
    public List<MessageDto> getUnreadMessagesForUser(Long userId) {
        List<Message> messages = messageRepository.findUnreadMessagesForUser(userId);
        return messages.stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }
    
    // Convert Message entity to MessageDto
    private MessageDto convertToDto(Message message) {
        return new MessageDto(
            message.getId(),
            message.getSender().getId(),
            message.getReceiver().getId(),
            message.getSender().getName(),
            message.getReceiver().getName(),
            message.getSender().getProfileImageUrl(),
            message.getReceiver().getProfileImageUrl(),
            message.getText(),
            message.getCreatedAt()
        );
    }
}
