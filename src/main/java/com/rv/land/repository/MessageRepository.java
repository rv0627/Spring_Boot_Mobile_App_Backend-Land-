package com.rv.land.repository;

import com.rv.land.model.Message;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MessageRepository extends JpaRepository<Message, Long> {
    
    // Find all messages between two users
    @Query("SELECT m FROM Message m WHERE (m.sender.id = :userId1 AND m.receiver.id = :userId2) OR (m.sender.id = :userId2 AND m.receiver.id = :userId1) ORDER BY m.createdAt ASC")
    List<Message> findMessagesBetweenUsers(@Param("userId1") Long userId1, @Param("userId2") Long userId2);
    
    // Find recent conversations for a user
    @Query("SELECT DISTINCT m FROM Message m WHERE m.sender.id = :userId OR m.receiver.id = :userId ORDER BY m.createdAt DESC")
    List<Message> findRecentMessagesForUser(@Param("userId") Long userId);
    
    // Find unread messages for a user
    @Query("SELECT m FROM Message m WHERE m.receiver.id = :userId ORDER BY m.createdAt DESC")
    List<Message> findUnreadMessagesForUser(@Param("userId") Long userId);
}
