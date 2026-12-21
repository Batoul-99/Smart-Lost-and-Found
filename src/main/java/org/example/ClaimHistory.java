package org.example;

import java.time.LocalDateTime;

public class ClaimHistory {

    private int id;
    private int claimId;
    private ClaimStatus oldStatus;
    private ClaimStatus newStatus;
    private int changedBy;
    private String reason;
    private LocalDateTime changedAt;

    public ClaimHistory(int id, int claimId, ClaimStatus oldStatus, ClaimStatus newStatus, int changedBy, String reason, LocalDateTime changedAt) {
        this.id = id;
        this.claimId = claimId;
        this.oldStatus = oldStatus;
        this.newStatus = newStatus;
        this.changedBy = changedBy;
        this.reason = reason;
        this.changedAt = changedAt;
    }

    public int getId() {
        return id;
    }

    public int getClaimId() {
        return claimId;
    }

    public ClaimStatus getOldStatus() {
        return oldStatus;
    }

    public ClaimStatus getNewStatus() {
        return newStatus;
    }

    public int getChangedBy() {
        return changedBy;
    }

    public String getReason() {
        return reason;
    }

    public LocalDateTime getChangedAt() {
        return changedAt;
    }
}