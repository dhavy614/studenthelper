package com.studenthelper.dto;

public class MessageRequest {
    private Long recipientId;
    private String content;

    public MessageRequest() {}

    public MessageRequest(Long recipientId, String content) {
        this.recipientId = recipientId;
        this.content = content;
    }

    public Long getRecipientId() { return recipientId; }
    public void setRecipientId(Long recipientId) { this.recipientId = recipientId; }

    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }
}
