package com.chatting.app.client;

import com.chatting.app.models.Message;
import com.chatting.app.models.User;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import java.util.ArrayList;
import java.util.List;

public class ClientGUI extends Application {
    private ChatClient chatClient;
    private Stage primaryStage;
    private User currentUser;
    private TextArea messageDisplay;
    private TextField messageInput;
    private ListView<String> onlineUsersList;
    private ComboBox<String> userSelector;
    private Label statusLabel;

    @Override
    public void start(Stage stage) {
        this.primaryStage = stage;
        this.chatClient = new ChatClient(this);
        showLoginScreen();
    }

    private void showLoginScreen() {
        VBox loginPane = new VBox(10);
        loginPane.setPadding(new Insets(20));
        loginPane.setStyle("-fx-alignment: center;");

        Label titleLabel = new Label("Chat Application");
        titleLabel.setStyle("-fx-font-size: 24; -fx-font-weight: bold;");

        Label usernameLabel = new Label("Username:");
        TextField usernameField = new TextField();
        usernameField.setPromptText("Enter your username");
        usernameField.setMaxWidth(300);

        Label hostLabel = new Label("Server Host:");
        TextField hostField = new TextField("localhost");
        hostField.setMaxWidth(300);

        Label portLabel = new Label("Server Port:");
        Spinner<Integer> portSpinner = new Spinner<>(1, 65535, 5000);
        portSpinner.setMaxWidth(300);

        Button loginButton = new Button("Login");
        loginButton.setStyle("-fx-font-size: 14; -fx-padding: 10;");

        loginButton.setOnAction(e -> {
            String username = usernameField.getText().trim();
            String host = hostField.getText().trim();
            int port = portSpinner.getValue();

            if (username.isEmpty()) {
                showAlert("Error", "Please enter a username");
                return;
            }

            if (chatClient.connect(host, port)) {
                chatClient.login(username);
                currentUser = new User(0, username);
                chatClient.setCurrentUser(currentUser);
            } else {
                showAlert("Error", "Failed to connect to server");
            }
        });

        loginPane.getChildren().addAll(
            titleLabel,
            new Separator(),
            usernameLabel, usernameField,
            hostLabel, hostField,
            portLabel, portSpinner,
            loginButton
        );

        Scene loginScene = new Scene(loginPane, 400, 300);
        primaryStage.setScene(loginScene);
        primaryStage.setTitle("Chat App - Login");
        primaryStage.show();
    }

    public void onLoginSuccess(int userId, String username) {
        Platform.runLater(() -> {
            currentUser.setUserId(userId);
            showChatScreen();
        });
    }

    private void showChatScreen() {
        BorderPane mainPane = new BorderPane();

        VBox topPane = createTopPane();
        VBox centerPane = createCenterPane();
        VBox rightPane = createRightPane();
        VBox bottomPane = createBottomPane();

        mainPane.setTop(topPane);
        mainPane.setCenter(centerPane);
        mainPane.setRight(rightPane);
        mainPane.setBottom(bottomPane);

        Scene chatScene = new Scene(mainPane, 900, 600);
        primaryStage.setScene(chatScene);
        primaryStage.setTitle("Chat App - " + currentUser.getUsername());
        primaryStage.setOnCloseRequest(e -> chatClient.disconnect());

        chatClient.requestUsersList();
    }

    private VBox createTopPane() {
        VBox topPane = new VBox(5);
        topPane.setPadding(new Insets(10));
        topPane.setStyle("-fx-border-color: #cccccc; -fx-border-width: 0 0 1 0;");

        Label titleLabel = new Label("Welcome, " + currentUser.getUsername());
        titleLabel.setStyle("-fx-font-size: 16; -fx-font-weight: bold;");

        statusLabel = new Label("Status: Online");
        statusLabel.setStyle("-fx-text-fill: green;");

        topPane.getChildren().addAll(titleLabel, statusLabel);
        return topPane;
    }

    private VBox createCenterPane() {
        VBox centerPane = new VBox(10);
        centerPane.setPadding(new Insets(10));

        Label chatLabel = new Label("Messages:");
        messageDisplay = new TextArea();
        messageDisplay.setEditable(false);
        messageDisplay.setWrapText(true);
        messageDisplay.setStyle("-fx-font-family: 'Courier New'; -fx-font-size: 11;");

        VBox.setVgrow(messageDisplay, javafx.scene.layout.Priority.ALWAYS);
        centerPane.getChildren().addAll(chatLabel, messageDisplay);
        return centerPane;
    }

    private VBox createRightPane() {
        VBox rightPane = new VBox(10);
        rightPane.setPadding(new Insets(10));
        rightPane.setStyle("-fx-border-color: #cccccc; -fx-border-width: 0 0 0 1;");
        rightPane.setPrefWidth(200);

        Label onlineLabel = new Label("Online Users:");
        onlineLabel.setStyle("-fx-font-weight: bold;");

        onlineUsersList = new ListView<>();
        onlineUsersList.setPrefHeight(300);

        VBox.setVgrow(onlineUsersList, javafx.scene.layout.Priority.ALWAYS);
        rightPane.getChildren().addAll(onlineLabel, onlineUsersList);
        return rightPane;
    }

    private VBox createBottomPane() {
        VBox bottomPane = new VBox(5);
        bottomPane.setPadding(new Insets(10));
        bottomPane.setStyle("-fx-border-color: #cccccc; -fx-border-width: 1 0 0 0;");

        HBox messageTypeBox = new HBox(10);
        Label typeLabel = new Label("Message Type:");
        userSelector = new ComboBox<>();
        userSelector.getItems().add("Broadcast (All)");
        userSelector.setValue("Broadcast (All)");
        userSelector.setPrefWidth(200);

        messageTypeBox.getChildren().addAll(typeLabel, userSelector);

        HBox inputBox = new HBox(5);
        messageInput = new TextField();
        messageInput.setPromptText("Type your message here...");

        Button sendButton = new Button("Send");
        sendButton.setStyle("-fx-padding: 10;");
        sendButton.setOnAction(e -> sendMessage());

        HBox.setHgrow(messageInput, javafx.scene.layout.Priority.ALWAYS);
        inputBox.getChildren().addAll(messageInput, sendButton);

        messageInput.setOnKeyPressed(e -> {
            if (e.getCode() == javafx.scene.input.KeyCode.ENTER) {
                sendMessage();
            }
        });

        bottomPane.getChildren().addAll(messageTypeBox, inputBox);
        return bottomPane;
    }

    private void sendMessage() {
        String content = messageInput.getText().trim();
        if (content.isEmpty()) {
            return;
        }

        String selectedUser = userSelector.getValue();
        if (selectedUser.equals("Broadcast (All)")) {
            chatClient.sendBroadcastMessage(content);
        } else {
            chatClient.sendPrivateMessage(selectedUser, content);
        }

        messageInput.clear();
    }

    public void displayMessage(Message message) {
        Platform.runLater(() -> {
            String displayText = String.format("[%s] %s: %s\n",
                message.getTimestamp().format(java.time.format.DateTimeFormatter.ofPattern("HH:mm:ss")),
                message.getSender().getUsername(),
                message.getContent()
            );
            messageDisplay.appendText(displayText);
        });
    }

    public void updateOnlineUsers(String usersList) {
        Platform.runLater(() -> {
            String[] users = usersList.split(",");
            List<String> userList = new ArrayList<>();
            for (String user : users) {
                user = user.trim();
                if (!user.isEmpty() && !user.equals(currentUser.getUsername())) {
                    userList.add(user);
                }
            }

            onlineUsersList.getItems().setAll(userList);
            userSelector.getItems().setAll("Broadcast (All)");
            userSelector.getItems().addAll(userList);
            userSelector.setValue("Broadcast (All)");
        });
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
