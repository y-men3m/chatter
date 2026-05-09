package com.chatting.app.utils;

import com.chatting.app.models.Message;
import com.chatting.app.models.MessageType;
import com.chatting.app.models.User;

public class MessageParser {
    public static String encode(Message message) {
        StringBuilder sb = new StringBuilder();
        sb.append(message.getMessageId()).append("|");
        sb.append(message.getSender().getUserId()).append("|");
        sb.append(message.getSender().getUsername()).append("|");
        sb.append(message.getReceiver() != null ? message.getReceiver().getUserId() : -1).append("|");
        sb.append(message.getReceiver() != null ? message.getReceiver().getUsername() : "").append("|");
        sb.append(message.getContent()).append("|");
        sb.append(message.getType()).append("|");
        sb.append(message.getTimestamp());
        return sb.toString();
    }

    public static Message decode(String rawMessage) {
        String[] parts = rawMessage.split("\\|", 8);

        int messageId = Integer.parseInt(parts[0]);
        int senderId = Integer.parseInt(parts[1]);
        String senderName = parts[2];
        int receiverId = Integer.parseInt(parts[3]);
        String receiverName = parts[4];
        String content = parts[5];
        MessageType type = MessageType.valueOf(parts[6]);

        User sender = new User(senderId, senderName);
        User receiver = receiverId != -1 ? new User(receiverId, receiverName) : null;

        return new Message(messageId, sender, receiver, content, type);
    }
}
