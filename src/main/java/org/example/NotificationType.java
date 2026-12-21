package org.example;

public enum NotificationType {

    MATCH("Potential Match"),
    CLAIM("Claim Update"),
    REPORT("Report Update"),
    SYSTEM("System");

    private final String label;

    NotificationType(String label) {
        this.label = label;
    }

    @Override
    public String toString() {
        return label;
    }

}
