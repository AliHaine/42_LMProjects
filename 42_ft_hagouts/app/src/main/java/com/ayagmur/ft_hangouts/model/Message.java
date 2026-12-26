package com.ayagmur.ft_hangouts.model;

public class Message {
    private long id;
    private long contactId;
    private String body;
    private boolean sent;
    private long timestamp;

    public Message() {}

    public Message(long id, long contactId, String body, boolean sent, long timestamp) {
        this.id = id;
        this.contactId = contactId;
        this.body = body;
        this.sent = sent;
        this.timestamp = timestamp;
    }

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public long getContactId() { return contactId; }
    public void setContactId(long contactId) { this.contactId = contactId; }

    public String getBody() { return body; }
    public void setBody(String body) { this.body = body; }

    public boolean isSent() { return sent; }
    public void setSent(boolean sent) { this.sent = sent; }

    public long getTimestamp() { return timestamp; }
    public void setTimestamp(long timestamp) { this.timestamp = timestamp; }
}