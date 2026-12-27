package com.ayagmur.ft_hangouts.model;

public class Message {
    private long contactId;
    private String body;
    private boolean sent;
    private long timestamp;

    public Message() {}

    public Message(long contactId, String body, boolean sent, long timestamp) {
        this.contactId = contactId;
        this.body = body;
        this.sent = sent;
        this.timestamp = timestamp;
    }

    public long getContactId() { return contactId; }
    public void setContactId(long contactId) { this.contactId = contactId; }

    public String getBody() { return body; }
    public void setBody(String body) { this.body = body; }

    public boolean isSent() { return sent; }
    public void setSent(boolean sent) { this.sent = sent; }

    public long getTimestamp() { return timestamp; }
    public void setTimestamp(long timestamp) { this.timestamp = timestamp; }
}