package com.chatting.app.server;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

import com.chatting.app.models.Message;
import com.chatting.app.models.User;

public class ChatService {
    private List<User> onlineUsers;
    private List<Message> messageHistory;
    private int messageCounter;
    private int userIdCounter;

    public ChatService() {
        this.onlineUsers = new CopyOnWriteArrayList<>();
        this.messageHistory = new CopyOnWriteArrayList<>();
        this.messageCounter = 0;
        this.userIdCounter = 1;
    }

    public User registerUser(String username) {
        User user = new User(userIdCounter++, username);
        onlineUsers.add(user);
        return user;
    }

    public void removeUser(User user) {
        onlineUsers.remove(user);
    }

    public List<User> getOnlineUsers() {
        return new ArrayList<>(onlineUsers);
    }

    public void broadcastMessage(Message message) {
        messageHistory.add(message);
    }

    public void sendPrivateMessage(Message message) {
        messageHistory.add(message);
    }

    public void saveMessage(Message message) {
        messageHistory.add(message);
    }

    public List<Message> getMessageHistory() {
        return new ArrayList<>(messageHistory);
    }

    public int getNextMessageId() {
        return messageCounter++;
    }

    public User getUserById(int userId) {
        for (User user : onlineUsers) {
            if (user.getUserId() == userId) {
                return user;
            }
        }
        return null;
    }

    public User getUserByUsername(String username) {
        for (User user : onlineUsers) {
            if (user.getUsername().equals(username)) {
                return user;
            }
        }
        return null;
    }
}
