package com.rv.land.dto;

import java.sql.Timestamp;

public class MessageDto {
    private Long id;
    private Long senderId;
    private Long receiverId;
    private String senderName;
    private String receiverName;
    private String senderProfileImageUrl;
    private String receiverProfileImageUrl;
    private String text;
    private Timestamp createdAt;

    // Constructors
    public MessageDto() {}

    public MessageDto(Long id, Long senderId, Long receiverId, String senderName, String receiverName, String senderProfileImageUrl, String receiverProfileImageUrl, String text, Timestamp createdAt) {
        this.id = id;
        this.senderId = senderId;
        this.receiverId = receiverId;
        this.senderName = senderName;
        this.receiverName = receiverName;
        this.senderProfileImageUrl = senderProfileImageUrl;
        this.receiverProfileImageUrl = receiverProfileImageUrl;
        this.text = text;
        this.createdAt = createdAt;
    }

    // Getters and setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getSenderId() {
        return senderId;
    }

    public void setSenderId(Long senderId) {
        this.senderId = senderId;
    }

    public Long getReceiverId() {
        return receiverId;
    }

    public void setReceiverId(Long receiverId) {
        this.receiverId = receiverId;
    }

    public String getSenderName() {
        return senderName;
    }

    public void setSenderName(String senderName) {
        this.senderName = senderName;
    }

    public String getReceiverName() {
        return receiverName;
    }

    public void setReceiverName(String receiverName) {
        this.receiverName = receiverName;
    }

    public String getSenderProfileImageUrl() {
        return senderProfileImageUrl;
    }

    public void setSenderProfileImageUrl(String senderProfileImageUrl) {
        this.senderProfileImageUrl = senderProfileImageUrl;
    }

    public String getReceiverProfileImageUrl() {
        return receiverProfileImageUrl;
    }

    public void setReceiverProfileImageUrl(String receiverProfileImageUrl) {
        this.receiverProfileImageUrl = receiverProfileImageUrl;
    }

    public String getText() {
        return text;
    }

    public void setText(String text) {
        this.text = text;
    }

    public Timestamp getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Timestamp createdAt) {
        this.createdAt = createdAt;
    }
}
