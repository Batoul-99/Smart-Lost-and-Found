package org.example;

import java.time.LocalDateTime;

public class Notification {
    private int id;
    private int userId;
    private NotificationType type;
    private String message;

    private Integer relatedReportId;
    private Integer relatedClaimId;

    private boolean read = false;
    private LocalDateTime createdAt;


    public Notification() {
    }


    public Notification(int userId, NotificationType type, String message,
                        Integer relatedReportId, Integer relatedClaimId) {

        this.userId = userId;
        this.type = type;
        this.message = message;
        this.relatedReportId = relatedReportId;
        this.relatedClaimId = relatedClaimId;
    }


    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }


    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }


    public NotificationType getType() {
        return type;
    }

    public void setType(NotificationType type) {
        this.type = type;
    }


    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }


    public Integer getRelatedReportId() {
        return relatedReportId;
    }

    public void setRelatedReportId(Integer relatedReportId) {
        this.relatedReportId = relatedReportId;
    }


    public Integer getRelatedClaimId() {
        return relatedClaimId;
    }

    public void setRelatedClaimId(Integer relatedClaimId) {
        this.relatedClaimId = relatedClaimId;
    }


    public boolean isRead() {
        return read;
    }

    public void setRead(boolean read) {
        this.read = read;
    }


    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
