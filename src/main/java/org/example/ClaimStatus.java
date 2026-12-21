package org.example;

public enum ClaimStatus {

    PENDING("Pending"),
    UNDER_REVIEW("Under Review"),
    APPROVED("Approved"),
    REJECTED("Rejected"),
    RETURNED("Returned");

    private String label;

    ClaimStatus(String label) {
        this.label = label;
    }

    @Override
    public String toString() {
        return label;
    }
}
