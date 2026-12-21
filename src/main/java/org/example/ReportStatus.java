package org.example;

public enum ReportStatus {
    OPEN("Open"),
    RESOLVED("Resolved"),
    RETURNED("Returned"),
    EXPIRED("Expired"),
    CLOSED("Closed");

    private String label;

    ReportStatus(String label) {
        this.label = label;
    }

    @Override
    public String toString() {
        return label;
    }
}