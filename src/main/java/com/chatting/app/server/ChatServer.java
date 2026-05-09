package com.chatting.app.server;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

public class ChatServer {
    private ServerSocket serverSocket;
    private List<ClientHandler> clients;
    private ChatService chatService;
    private Map<String, ClientHandler> clientsByUsername;

    public ChatServer(int port) throws IOException {
        this.serverSocket = new ServerSocket(port);
        this.clients = new CopyOnWriteArrayList<>();
        this.chatService = new ChatService();
        this.clientsByUsername = new ConcurrentHashMap<>();
    }

    public void startServer() {
        System.out.println("Chat Server started on port " + serverSocket.getLocalPort());

        while (true) {
            try {
                Socket clientSocket = serverSocket.accept();
                ClientHandler handler = new ClientHandler(clientSocket, chatService, this);
                clients.add(handler);

                Thread clientThread = new Thread(handler);
                clientThread.setDaemon(true);
                clientThread.start();

                System.out.println("New client connected");
            } catch (IOException e) {
                System.err.println("Error accepting client: " + e.getMessage());
            }
        }
    }

    public void broadcastToAllClients(String message) {
        for (ClientHandler client : clients) {
            if (client.getUser() != null) {
                client.sendMessage(message);
            }
        }
    }

    public void sendToClient(String username, String message) {
        for (ClientHandler client : clients) {
            if (client.getUser() != null && client.getUser().getUsername().equals(username)) {
                client.sendMessage(message);
                return;
            }
        }
    }

    public void removeClient(ClientHandler handler) {
        clients.remove(handler);
    }

    public ChatService getChatService() {
        return chatService;
    }

    public static void main(String[] args) {
        try {
            ChatServer server = new ChatServer(5000);
            server.startServer();
        } catch (IOException e) {
            System.err.println("Failed to start server: " + e.getMessage());
        }
    }
}
