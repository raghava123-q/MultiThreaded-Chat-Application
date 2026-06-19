package com.example.chatapp.websocket;

import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.logging.Level;
import java.util.logging.Logger;

public class ChatWebSocketHandler extends TextWebSocketHandler {
    private static final Logger LOGGER = Logger.getLogger(ChatWebSocketHandler.class.getName());
    
    // Maps username -> session
    private static final Map<String, WebSocketSession> activeSessions = new ConcurrentHashMap<>();
    // Maps session ID -> username (for lookup on disconnect)
    private static final Map<String, String> sessionUsernames = new ConcurrentHashMap<>();

    @Override
    public void afterConnectionEstablished(WebSocketSession session) {
        LOGGER.info("New WebSocket connection established: " + session.getId());
    }

    @Override
    protected void handleTextMessage(WebSocketSession session, TextMessage message) throws Exception {
        String payload = message.getPayload().trim();

        if (payload.startsWith("REGISTER ")) {
            handleRegistration(session, payload.substring(9).trim());
        } else {
            String username = sessionUsernames.get(session.getId());
            if (username == null) {
                session.sendMessage(new TextMessage("[SYSTEM] You must register first."));
                return;
            }

            if (payload.equalsIgnoreCase("/exit")) {
                session.close();
            } else if (payload.equalsIgnoreCase("/users")) {
                sendConnectedUsers(session, username);
            } else if (payload.startsWith("/msg ")) {
                sendPrivateMessage(username, payload);
            } else {
                // Broadcast standard message
                String formattedMessage = String.format("[%s]: %s", username, payload);
                broadcast(formattedMessage, null);
            }
        }
    }

    private void handleRegistration(WebSocketSession session, String username) throws IOException {
        if (username.isEmpty()) {
            session.sendMessage(new TextMessage("REGISTRATION_FAILED:Username cannot be empty."));
            return;
        }

        // Check if username is already in use
        if (activeSessions.containsKey(username)) {
            session.sendMessage(new TextMessage("REGISTRATION_FAILED:Username is already active in chat."));
            return;
        }

        // Register user session
        activeSessions.put(username, session);
        sessionUsernames.put(session.getId(), username);

        session.sendMessage(new TextMessage("REGISTRATION_SUCCESS:" + username));
        broadcast("[SERVER] " + username + " joined the chat.", null);
        LOGGER.info("User registered to WebSocket: " + username);
    }

    private void sendConnectedUsers(WebSocketSession session, String currentUser) throws IOException {
        List<String> users = new ArrayList<>(activeSessions.keySet());
        Collections.sort(users);

        StringBuilder sb = new StringBuilder();
        sb.append("Connected Users:\n");
        int count = 1;
        for (String user : users) {
            sb.append(count++).append(". ").append(user);
            if (user.equals(currentUser)) {
                sb.append(" (You)");
            }
            sb.append("\n");
        }
        session.sendMessage(new TextMessage(sb.toString().trim()));
    }

    private void sendPrivateMessage(String sender, String rawMessage) throws IOException {
        String[] parts = rawMessage.split("\\s+", 3);
        WebSocketSession senderSession = activeSessions.get(sender);

        if (parts.length < 3) {
            if (senderSession != null) {
                senderSession.sendMessage(new TextMessage("[SYSTEM] Invalid format. Use: /msg <username> <message>"));
            }
            return;
        }

        String target = parts[1];
        String messageBody = parts[2];

        if (target.equalsIgnoreCase(sender)) {
            if (senderSession != null) {
                senderSession.sendMessage(new TextMessage("[SYSTEM] You cannot send a private message to yourself."));
            }
            return;
        }

        WebSocketSession targetSession = activeSessions.get(target);
        if (targetSession == null) {
            if (senderSession != null) {
                senderSession.sendMessage(new TextMessage("[SYSTEM] User '" + target + "' is not online."));
            }
            return;
        }

        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss"));
        String formattedMsgForTarget = String.format("[%s] [Private from %s]: %s", timestamp, sender, messageBody);
        String formattedMsgForSender = String.format("[%s] [Private to %s]: %s", timestamp, target, messageBody);

        targetSession.sendMessage(new TextMessage(formattedMsgForTarget));
        if (senderSession != null) {
            senderSession.sendMessage(new TextMessage(formattedMsgForSender));
        }
    }

    private void broadcast(String message, String excludeUsername) {
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss"));
        String formattedMessage = String.format("[%s] %s", timestamp, message);

        TextMessage textMessage = new TextMessage(formattedMessage);
        activeSessions.forEach((username, session) -> {
            if (excludeUsername == null || !username.equalsIgnoreCase(excludeUsername)) {
                try {
                    if (session.isOpen()) {
                        session.sendMessage(textMessage);
                    }
                } catch (IOException e) {
                    LOGGER.log(Level.WARNING, "Error broadcasting message to user: " + username, e);
                }
            }
        });
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) {
        String username = sessionUsernames.remove(session.getId());
        if (username != null) {
            activeSessions.remove(username);
            broadcast("[SERVER] " + username + " left the chat.", null);
            LOGGER.info("WebSocket connection closed for user: " + username);
        }
    }
}
