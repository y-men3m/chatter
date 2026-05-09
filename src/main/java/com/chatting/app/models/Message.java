package com.chatting.app.models;

import java.time.LocalDateTime;

public class Message {
    private int messageId;
    private User sender;
    private User receiver;
    private String content;
    private LocalDateTime timestamp;
    private MessageType type;

    public Message(int messageId, User sender, User receiver, String content, MessageType type) {
        this.messageId = messageId;
        this.sender = sender;
        this.receiver = receiver;
        this.content = content;
        this.timestamp = LocalDateTime.now();
        this.type = type;
    }

    public int getMessageId() {
        return messageId;
    }

    public void setMessageId(int messageId) {
        this.messageId = messageId;
    }

    public User getSender() {
        return sender;
    }

    public void setSender(User sender) {
        this.sender = sender;
    }

    public User getReceiver() {
        return receiver;
    }

    public void setReceiver(User receiver) {
        this.receiver = receiver;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }

    public MessageType getType() {
        return type;
    }

    public void setType(MessageType type) {
        this.type = type;
    }

    @Override
    public String toString() {
        return String.format("[%s] %s -> %s: %s", timestamp, sender.getUsername(),
            receiver != null ? receiver.getUsername() : "ALL", content);
    }
}
