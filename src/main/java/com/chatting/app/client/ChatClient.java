package com.chatting.app.client;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;

import com.chatting.app.models.User;

public class ChatClient {
    private Socket socket;
    private BufferedReader input;
    private PrintWriter output;
    private User currentUser;
    private ClientReceiverThread receiverThread;
    private ClientGUI gui;

    public ChatClient(ClientGUI gui) {
        this.gui = gui;
    }

    public boolean connect(String host, int port) {
        try {
            socket = new Socket(host, port);
            input = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            output = new PrintWriter(socket.getOutputStream(), true);

            receiverThread = new ClientReceiverThread(input, gui);
            Thread thread = new Thread(receiverThread);
            thread.setDaemon(true);
            thread.start();

            return true;
        } catch (IOException e) {
            System.err.println("Failed to connect to server: " + e.getMessage());
            return false;
        }
    }

    public void login(String username) {
        if (output != null) {
            output.println(username);
        }
    }

    public void sendBroadcastMessage(String content) {
        if (output != null) {
            output.println("BROADCAST||" + content);
        }
    }

    public void sendPrivateMessage(String receiverName, String content) {
        if (output != null) {
            output.println("PRIVATE|" + receiverName + "|" + content);
        }
    }

    public void requestUsersList() {
        if (output != null) {
            output.println("GET_USERS||");
        }
    }

    public void setCurrentUser(User user) {
        this.currentUser = user;
    }

    public User getCurrentUser() {
        return currentUser;
    }

    public void disconnect() {
        try {
            if (socket != null && !socket.isClosed()) {
                socket.close();
            }
        } catch (IOException e) {
            System.err.println("Error disconnecting: " + e.getMessage());
        }
    }
}
