
package com.example.pocketlaw;

import com.google.firebase.Timestamp;
import java.util.List;

public class ChatSummary {
    private String chatId;
    private List<String> participants;
    private String otherDisplayName;
    private String lastMessagePreview;
    private Timestamp lastTimestamp; // use Firebase Timestamp

    public ChatSummary() {}

    public String getChatId() { return chatId; }
    public List<String> getParticipants() { return participants; }
    public String getOtherDisplayName() { return otherDisplayName; }
    public String getLastMessagePreview() { return lastMessagePreview; }
    public Timestamp getLastTimestamp() { return lastTimestamp; }

    public void setChatId(String chatId) { this.chatId = chatId; }
    public void setParticipants(List<String> participants) { this.participants = participants; }
    public void setOtherDisplayName(String otherDisplayName) { this.otherDisplayName = otherDisplayName; }
    public void setLastMessagePreview(String lastMessagePreview) { this.lastMessagePreview = lastMessagePreview; }
    public void setLastTimestamp(Timestamp lastTimestamp) { this.lastTimestamp = lastTimestamp; }
}
