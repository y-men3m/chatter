package com.chatting.app.server;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;

import com.chatting.app.models.Message;
import com.chatting.app.models.MessageType;
import com.chatting.app.models.User;
import com.chatting.app.utils.MessageParser;

public class ClientHandler implements Runnable {
    private Socket socket;
    private BufferedReader input;
    private PrintWriter output;
    private User user;
    private ChatService chatService;
    private ChatServer chatServer;

    public ClientHandler(Socket socket, ChatService chatService, ChatServer chatServer) throws IOException {
        this.socket = socket;
        this.chatService = chatService;
        this.chatServer = chatServer;
        this.input = new BufferedReader(new InputStreamReader(socket.getInputStream()));
        this.output = new PrintWriter(socket.getOutputStream(), true);
    }

    @Override
    public void run() {
        try {
            String username = input.readLine();
            if (username == null || username.trim().isEmpty()) {
                return;
            }

            user = chatService.registerUser(username);
            System.out.println("User registered: " + user.getUsername());

            output.println("LOGIN_SUCCESS|" + user.getUserId() + "|" + user.getUsername());

            String rawMessage;
            while ((rawMessage = input.readLine()) != null) {
                handleMessage(rawMessage);
            }
        } catch (IOException e) {
            System.err.println("Error in ClientHandler: " + e.getMessage());
        } finally {
            disconnect();
        }
    }

    private void handleMessage(String rawMessage) {
        String[] parts = rawMessage.split("\\|", 3);

        if (parts.length < 3) return;

        String messageType = parts[0];
        String receiver = parts[1];
        String content = parts[2];

        if (messageType.equals("BROADCAST")) {
            broadcastMessage(content);
        } else if (messageType.equals("PRIVATE")) {
            sendPrivateMessage(receiver, content);
        } else if (messageType.equals("GET_USERS")) {
            sendUsersList();
        }
    }

    private void broadcastMessage(String content) {
        Message message = new Message(
            chatService.getNextMessageId(),
            user,
            null,
            content,
            MessageType.BROADCAST
        );
        chatService.broadcastMessage(message);
        chatServer.broadcastToAllClients(MessageParser.encode(message));
    }

    private void sendPrivateMessage(String receiverName, String content) {
        User receiver = chatService.getUserByUsername(receiverName);
        if (receiver != null) {
            Message message = new Message(
                chatService.getNextMessageId(),
                user,
                receiver,
                content,
                MessageType.PRIVATE
            );
            chatService.sendPrivateMessage(message);
            chatServer.sendToClient(receiver.getUsername(), MessageParser.encode(message));
        }
    }

    private void sendUsersList() {
        StringBuilder sb = new StringBuilder("USERS_LIST|");
        for (User u : chatService.getOnlineUsers()) {
            sb.append(u.getUsername()).append(",");
        }
        output.println(sb.toString());
    }

    public void sendMessage(String message) {
        output.println(message);
    }

    public User getUser() {
        return user;
    }

    private void disconnect() {
        try {
            if (user != null) {
                chatService.removeUser(user);
                System.out.println("User disconnected: " + user.getUsername());

                Message sysMsg = new Message(
                    chatService.getNextMessageId(),
                    new User(-1, "SYSTEM"),
                    null,
                    user.getUsername() + " left the chat",
                    MessageType.SYSTEM
                );
                chatServer.broadcastToAllClients(MessageParser.encode(sysMsg));
            }
            socket.close();
        } catch (IOException e) {
            System.err.println("Error closing socket: " + e.getMessage());
        }
    }
}
