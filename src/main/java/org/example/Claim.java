package org.example;

import java.time.LocalDateTime;

public class Claim {

    private int id;
    private int foundReportId;
    private Integer lostReportId;
    private int claimantId;

    private String ownershipExplanation;
    private String identifyingDetails;

    private ClaimStatus status = ClaimStatus.PENDING;

    private Integer reviewerId;
    private LocalDateTime decisionDate;
    private String decisionReason;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    //  when display claims in TableView
    private String foundReportTitle;
    private String claimantName;

    public Claim() {
    }

    public Claim(int foundReportId, Integer lostReportId, int claimantId, String ownershipExplanation, String identifyingDetails) {
        this.foundReportId = foundReportId;
        this.lostReportId = lostReportId;
        this.claimantId = claimantId;
        this.ownershipExplanation = ownershipExplanation;
        this.identifyingDetails = identifyingDetails;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getFoundReportId() {
        return foundReportId;
    }

    public void setFoundReportId(int foundReportId) {
        this.foundReportId = foundReportId;
    }

    public Integer getLostReportId() {
        return lostReportId;
    }

    public void setLostReportId(Integer lostReportId) {
        this.lostReportId = lostReportId;
    }

    public int getClaimantId() {
        return claimantId;
    }

    public void setClaimantId(int claimantId) {
        this.claimantId = claimantId;
    }

    public String getOwnershipExplanation() {
        return ownershipExplanation;
    }

    public void setOwnershipExplanation(String ownershipExplanation) {
        this.ownershipExplanation = ownershipExplanation;
    }

    public String getIdentifyingDetails() {
        return identifyingDetails;
    }

    public void setIdentifyingDetails(String identifyingDetails) {
        this.identifyingDetails = identifyingDetails;
    }

    public ClaimStatus getStatus() {
        return status;
    }

    public void setStatus(ClaimStatus status) {
        this.status = status;
    }

    public Integer getReviewerId() {
        return reviewerId;
    }

    public void setReviewerId(Integer reviewerId) {
        this.reviewerId = reviewerId;
    }

    public LocalDateTime getDecisionDate() {
        return decisionDate;
    }

    public void setDecisionDate(LocalDateTime decisionDate) {
        this.decisionDate = decisionDate;
    }

    public String getDecisionReason() {
        return decisionReason;
    }

    public void setDecisionReason(String decisionReason) {
        this.decisionReason = decisionReason;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    public String getFoundReportTitle() {
        return foundReportTitle;
    }

    public void setFoundReportTitle(String foundReportTitle) {
        this.foundReportTitle = foundReportTitle;
    }

    public String getClaimantName() {
        return claimantName;
    }

    public void setClaimantName(String claimantName) {
        this.claimantName = claimantName;
    }
}