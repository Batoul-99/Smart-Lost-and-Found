package org.example;

import java.util.ArrayList;

// one item report inside the JSON file
// Gson maps every JSON key to the field with the same name:
//   "reportId" <-> reportId, "reportType" <-> reportType, ...
// passwords, private details and claim evidence are NOT in this class, so they are never exported
public class ReportJson {

    private int reportId;
    private String reportType;            // "LOST" or "FOUND"
    private String title;
    private String category;              // category name, ex: "Electronic Devices"
    private String description;
    private String color;
    private String brand;
    private String distinguishingFeatures;
    private String itemDate;              // "2026-11-18"
    private String locationDescription;
    private String heldAt;                // only for found reports
    private String reportStatus;          // "OPEN", "RETURNED", ...
    private String createdAt;             // "2026-11-18 10:15"
    private ArrayList<Integer> possibleMatchIds = new ArrayList<>();
    private ArrayList<String> historySummary = new ArrayList<>();
    private ArrayList<String> claimSummary = new ArrayList<>();

    // Gson needs a constructor without parameters
    public ReportJson() {
    }

    public int getReportId() {
        return reportId;
    }

    public void setReportId(int reportId) {
        this.reportId = reportId;
    }

    public String getReportType() {
        return reportType;
    }

    public void setReportType(String reportType) {
        this.reportType = reportType;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getColor() {
        return color;
    }

    public void setColor(String color) {
        this.color = color;
    }

    public String getBrand() {
        return brand;
    }

    public void setBrand(String brand) {
        this.brand = brand;
    }

    public String getDistinguishingFeatures() {
        return distinguishingFeatures;
    }

    public void setDistinguishingFeatures(String distinguishingFeatures) {
        this.distinguishingFeatures = distinguishingFeatures;
    }

    public String getItemDate() {
        return itemDate;
    }

    public void setItemDate(String itemDate) {
        this.itemDate = itemDate;
    }

    public String getLocationDescription() {
        return locationDescription;
    }

    public void setLocationDescription(String locationDescription) {
        this.locationDescription = locationDescription;
    }

    public String getHeldAt() {
        return heldAt;
    }

    public void setHeldAt(String heldAt) {
        this.heldAt = heldAt;
    }

    public String getReportStatus() {
        return reportStatus;
    }

    public void setReportStatus(String reportStatus) {
        this.reportStatus = reportStatus;
    }

    public String getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(String createdAt) {
        this.createdAt = createdAt;
    }

    public ArrayList<Integer> getPossibleMatchIds() {
        return possibleMatchIds;
    }

    public void setPossibleMatchIds(ArrayList<Integer> possibleMatchIds) {
        this.possibleMatchIds = possibleMatchIds;
    }

    public ArrayList<String> getHistorySummary() {
        return historySummary;
    }

    public void setHistorySummary(ArrayList<String> historySummary) {
        this.historySummary = historySummary;
    }

    public ArrayList<String> getClaimSummary() {
        return claimSummary;
    }

    public void setClaimSummary(ArrayList<String> claimSummary) {
        this.claimSummary = claimSummary;
    }
}
