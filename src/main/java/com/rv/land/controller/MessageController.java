package com.rv.land.controller;

import com.rv.land.service.MessageService;
import com.rv.land.dto.MessageDto;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/messages")
public class MessageController {
    
    @Autowired
    private MessageService messageService;
    
    // Send a message
    @PostMapping("/send")
    public ResponseEntity<MessageDto> sendMessage(@RequestBody Map<String, Object> request) {
        try {
            Long senderId = Long.parseLong(request.get("senderId").toString());
            Long receiverId = Long.parseLong(request.get("receiverId").toString());
            String text = request.get("text").toString();
            
            MessageDto message = messageService.sendMessage(senderId, receiverId, text);
            return ResponseEntity.ok(message);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
    
    // Get messages between two users
    @GetMapping("/conversation/{userId1}/{userId2}")
    public ResponseEntity<List<MessageDto>> getConversation(
            @PathVariable Long userId1,
            @PathVariable Long userId2) {
        try {
            List<MessageDto> messages = messageService.getMessagesBetweenUsers(userId1, userId2);
            return ResponseEntity.ok(messages);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
    
    // Get recent messages for a user
    @GetMapping("/recent/{userId}")
    public ResponseEntity<List<MessageDto>> getRecentMessages(@PathVariable Long userId) {
        try {
            List<MessageDto> messages = messageService.getRecentMessagesForUser(userId);
            return ResponseEntity.ok(messages);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
    
    // Get unread messages for a user
    @GetMapping("/unread/{userId}")
    public ResponseEntity<List<MessageDto>> getUnreadMessages(@PathVariable Long userId) {
        try {
            List<MessageDto> messages = messageService.getUnreadMessagesForUser(userId);
            return ResponseEntity.ok(messages);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
}
