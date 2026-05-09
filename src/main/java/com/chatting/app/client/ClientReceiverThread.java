package com.chatting.app.client;

import java.io.BufferedReader;
import java.io.IOException;

import com.chatting.app.models.Message;
import com.chatting.app.utils.MessageParser;

public class ClientReceiverThread implements Runnable {
    private BufferedReader input;
    private ClientGUI gui;

    public ClientReceiverThread(BufferedReader input, ClientGUI gui) {
        this.input = input;
        this.gui = gui;
    }

    @Override
    public void run() {
        try {
            String rawMessage;
            while ((rawMessage = input.readLine()) != null) {
                if (rawMessage.startsWith("LOGIN_SUCCESS")) {
                    handleLoginSuccess(rawMessage);
                } else if (rawMessage.startsWith("USERS_LIST")) {
                    handleUsersList(rawMessage);
                } else {
                    try {
                        Message message = MessageParser.decode(rawMessage);
                        gui.displayMessage(message);
                    } catch (Exception e) {
                        System.err.println("Error parsing message: " + e.getMessage());
                    }
                }
            }
        } catch (IOException e) {
            System.err.println("Connection lost: " + e.getMessage());
        }
    }

    private void handleLoginSuccess(String rawMessage) {
        String[] parts = rawMessage.split("\\|");
        if (parts.length >= 3) {
            int userId = Integer.parseInt(parts[1]);
            String username = parts[2];
            gui.onLoginSuccess(userId, username);
        }
    }

    private void handleUsersList(String rawMessage) {
        String[] parts = rawMessage.split("\\|", 2);
        if (parts.length >= 2) {
            String usersList = parts[1];
            gui.updateOnlineUsers(usersList);
        }
    }

    public void listenForMessages() {
        try {
            String rawMessage;
            while ((rawMessage = input.readLine()) != null) {
                Message message = MessageParser.decode(rawMessage);
                gui.displayMessage(message);
            }
        } catch (IOException e) {
            System.err.println("Error receiving messages: " + e.getMessage());
        }
    }
}
