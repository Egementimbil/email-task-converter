package com.egemen.emailtaskconverter.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Lob;

import java.time.LocalDateTime;

@Entity
public class Task {

    @Id
    private String id;

    private String subject;
    private String sender;

    @Lob
    private String preview;

    private LocalDateTime receivedAt;
    private String category;

    @Column(name = "is_read")
    private boolean read;

    private String status;
    private String assignedTo;

    public Task() {
    }

    public Task(String id, String subject, String sender, String preview,
                LocalDateTime receivedAt, String category, boolean read) {
        this.id = id;
        this.subject = subject;
        this.sender = sender;
        this.preview = preview;
        this.receivedAt = receivedAt;
        this.category = category;
        this.read = read;
        this.status = "NEW";
        this.assignedTo = null;
    }

    public String getId() {
        return id;
    }

    public String getSubject() {
        return subject;
    }

    public String getSender() {
        return sender;
    }

    public String getPreview() {
        return preview;
    }

    public LocalDateTime getReceivedAt() {
        return receivedAt;
    }

    public String getCategory() {
        return category;
    }

    public boolean isRead() {
        return read;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getAssignedTo() {
        return assignedTo;
    }

    public void setAssignedTo(String assignedTo) {
        this.assignedTo = assignedTo;
    }
}
