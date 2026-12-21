package org.example;

public enum ReportType {
    LOST("Lost"),
    FOUND("Found");

    private String label;

    ReportType(String label) {
        this.label = label;
    }

    @Override
    public String toString() {
        return label;
    }
}