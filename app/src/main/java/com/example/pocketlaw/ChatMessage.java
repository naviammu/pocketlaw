package com.example.pocketlaw;

import com.google.firebase.Timestamp;

public class ChatMessage {

    private String messageId;  // Firestore document ID for the message
    private String chatId;     // Chat document ID
    private String sender;     // UID of sender
    private String text;       // Message content
    private Timestamp timestamp; // When the message was sent

    // Required empty constructor for Firestore
    public ChatMessage() {}

    // Constructor
    public ChatMessage(String messageId, String chatId, String sender, String text, Timestamp timestamp) {
        this.messageId = messageId;
        this.chatId = chatId;
        this.sender = sender;
        this.text = text;
        this.timestamp = timestamp;
    }

    // Getters and Setters
    public String getMessageId() { return messageId; }
    public void setMessageId(String messageId) { this.messageId = messageId; }

    public String getChatId() { return chatId; }
    public void setChatId(String chatId) { this.chatId = chatId; }

    public String getSender() { return sender; }
    public void setSender(String sender) { this.sender = sender; }

    public String getText() { return text; }
    public void setText(String text) { this.text = text; }

    public Timestamp getTimestamp() { return timestamp; }
    public void setTimestamp(Timestamp timestamp) { this.timestamp = timestamp; }
}
