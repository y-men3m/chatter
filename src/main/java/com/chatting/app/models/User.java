package com.chatting.app.models;

public class User {
    private int userId;
    private String username;
    private UserStatus status;

    public User(int userId, String username) {
        this.userId = userId;
        this.username = username;
        this.status = UserStatus.ONLINE;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public UserStatus getStatus() {
        return status;
    }

    public void setStatus(UserStatus status) {
        this.status = status;
    }

    @Override
    public String toString() {
        return username + " (" + status + ")";
    }

    @Override
    public boolean equals(Object obj) {
        if (!(obj instanceof User)) return false;
        return this.userId == ((User) obj).userId;
    }
}
