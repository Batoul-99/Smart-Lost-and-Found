package org.example;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class HistoryEntry {

    private int id;
    private int reportId;
    private int changedById;
    private String changedByName;
    private String action;
    private String field;
    private String oldValue;
    private String newValue;
    private LocalDateTime changedAt;

    // used when reading from the database
    public HistoryEntry(int id, int reportId, int changedById, String changedByName, String action,
                        String field, String oldValue, String newValue, LocalDateTime changedAt) {
        this.id = id;
        this.reportId = reportId;
        this.changedById = changedById;
        this.changedByName = changedByName;
        this.action = action;
        this.field = field;
        this.oldValue = oldValue;
        this.newValue = newValue;
        this.changedAt = changedAt;
    }

    // used when creating a new history line
    public HistoryEntry(int reportId, int changedById, String action, String field, String oldValue, String newValue) {
        this(0, reportId, changedById, null, action, field, oldValue, newValue, null);
    }

    public int getId() {
        return id;
    }

    public int getReportId() {
        return reportId;
    }

    public int getChangedById() {
        return changedById;
    }

    public String getChangedByName() {
        return changedByName;
    }

    public String getAction() {
        return action;
    }

    public String getField() {
        return field;
    }

    public String getOldValue() {
        return oldValue;
    }

    public String getNewValue() {
        return newValue;
    }

    public LocalDateTime getChangedAt() {
        return changedAt;
    }

    public String getChangedAtText() {
        if (changedAt == null) {
            return "";
        }
        return changedAt.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));
    }
}
