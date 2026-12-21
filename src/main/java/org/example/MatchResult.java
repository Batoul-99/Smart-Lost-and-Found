package org.example;

import java.time.LocalDateTime;

public class MatchResult {
    private int id;
    private int lostReportId;
    private int foundReportId;
    private double score;
    private String scoreDetails;
    private MatchStatus status = MatchStatus.SUGGESTED;
    private LocalDateTime calculatedAt;
    private String foundReportTitle;

    public MatchResult() {
    }

    public MatchResult(int lostReportId, int foundReportId,double score, String scoreDetails) {

        this.lostReportId = lostReportId;
        this.foundReportId = foundReportId;
        this.score = score;
        this.scoreDetails = scoreDetails;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getLostReportId() {
        return lostReportId;
    }

    public void setLostReportId(int lostReportId) {
        this.lostReportId = lostReportId;
    }

    public int getFoundReportId() {
        return foundReportId;
    }

    public void setFoundReportId(int foundReportId) {
        this.foundReportId = foundReportId;
    }

    public double getScore() {
        return score;
    }

    public void setScore(double score) {
        this.score = score;
    }

    public String getScoreDetails() {
        return scoreDetails;
    }

    public void setScoreDetails(String scoreDetails) {
        this.scoreDetails = scoreDetails;
    }

    public MatchStatus getStatus() {
        return status;
    }

    public void setStatus(MatchStatus status) {
        this.status = status;
    }

    public LocalDateTime getCalculatedAt() {
        return calculatedAt;
    }

    public void setCalculatedAt(LocalDateTime calculatedAt) {
        this.calculatedAt = calculatedAt;
    }

    public String getFoundReportTitle() {
        return foundReportTitle;
    }

    public void setFoundReportTitle(String foundReportTitle) {
        this.foundReportTitle = foundReportTitle;
    }

}
