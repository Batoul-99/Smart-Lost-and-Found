package org.example;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

// the methods that change something return an error message, or null when everything is ok
public class ReportService {

    public static String create(ItemReport report) throws SQLException {
        User user = Session.getUser();
        if (user == null) {
            return "Please log in first";
        }
        String error = report.validate();
        if (error != null) {
            return error;
        }
        report.setOwnerId(user.getId());
        report.setStatus(ReportStatus.OPEN);

        int id = ReportDatabase.insertReport(report);
        report.setId(id);

        ArrayList<HistoryEntry> history = new ArrayList<>();
        history.add(new HistoryEntry(id, user.getId(), "CREATED", null, null, report.getType() + " report created"));
        HistoryDatabase.insertHistory(history);

        // Additional Feature: Proactive Automatic Matching
        if (report.getType() == ReportType.FOUND) {
            MatchingService.refreshMatchesInBackground(report.getId());
        }
        return null;
    }

    public static String update(ItemReport edited) throws SQLException {
        User user = Session.getUser();
        if (user == null) {
            return "Please log in first";
        }
        ItemReport current = ReportDatabase.loadReport(edited.getId());
        if (current == null) {
            return "This report does not exist anymore";
        }
        if (!Permissions.canEdit(user, current)) {
            return "You can only edit your own open reports";
        }
        String error = edited.validate();
        if (error != null) {
            return error;
        }

        List<HistoryEntry> changes = ReportDiff.compare(current, edited, user.getId());
        if (changes.isEmpty()) {
            return null;   // nothing changed
        }
        ReportDatabase.updateReport(edited);
        HistoryDatabase.insertHistory(changes);

        //Added for notification
        NotificationService.sendNotification(current.getOwnerId(), NotificationType.REPORT, "Your report " + edited.getTitle() + " has been updated.", current.getId(), null);

        // Automatically refresh affected matches
        MatchingService.refreshMatchesInBackground(current.getId());

        return null;
    }

    public static String delete(ItemReport report) throws SQLException {
        User user = Session.getUser();
        if (user == null) {
            return "Please log in first";
        }
        ItemReport current = ReportDatabase.loadReport(report.getId());
        if (current == null) {
            return "This report does not exist anymore";
        }
        if (!Permissions.canDelete(user, current)) {
            return "You can only delete your own open reports";
        }
        ReportDatabase.deleteReport(report.getId());
        return null;
    }

    public static String changeStatus(ItemReport report, ReportStatus newStatus) throws SQLException {
        User user = Session.getUser();
        if (user == null) {
            return "Please log in first";
        }
        ItemReport current = ReportDatabase.loadReport(report.getId());
        if (current == null) {
            return "This report does not exist anymore";
        }
        if (!Permissions.allowedStatuses(user, current).contains(newStatus)) {
            return "You are not allowed to set this report to " + newStatus;
        }
        ReportDatabase.updateStatus(current.getId(), newStatus);

        ArrayList<HistoryEntry> history = new ArrayList<>();
        history.add(new HistoryEntry(current.getId(), user.getId(), "STATUS_CHANGED", "Status",
                current.getStatus().toString(), newStatus.toString()));
        HistoryDatabase.insertHistory(history);
        report.setStatus(newStatus);

        //notify about l sattus inno changed
        NotificationService.sendNotification(current.getOwnerId(), NotificationType.REPORT, "Your report " + current.getTitle() + " is now " + newStatus.toString() + ".", current.getId(), null);

        // Refresh matches affected by report status changes
        MatchingService.refreshMatchesInBackground(current.getId());
        return null;
    }

    public static ItemReport getById(int id) throws SQLException {
        return ReportDatabase.loadReport(id);
    }

    public static List<HistoryEntry> getHistory(int reportId) throws SQLException {
        return HistoryDatabase.loadHistory(reportId);
    }

    public static String checkDates(SearchCriteria c) {
        if (c.getDateFrom() != null && c.getDateTo() != null && c.getDateFrom().isAfter(c.getDateTo())) {
            return "The 'from' date must be before the 'to' date";
        }
        return null;
    }

    // loads all the reports, then keeps only the ones that match the filters
    public static ObservableList<ItemReport> search(SearchCriteria c) throws SQLException {
        ObservableList<ItemReport> result = FXCollections.observableArrayList();
        for (ItemReport r : ReportDatabase.loadReports()) {
            if (matches(r, c)) {
                result.add(r);
            }
        }
        return result;
    }

    public static ObservableList<ItemReport> myReports(SearchCriteria c) throws SQLException {
        c.setOwnerId(Session.getUser().getId());
        return search(c);
    }

    private static boolean matches(ItemReport r, SearchCriteria c) {
        if (!isEmpty(c.getKeyword())) {
            String word = c.getKeyword().trim();
            if (!contains(r.getTitle(), word) && !contains(r.getDescription(), word)
                    && !contains(r.getBrand(), word) && !contains(r.getFeatures(), word)) {
                return false;
            }
        }
        if (c.getType() != null && r.getType() != c.getType()) {
            return false;
        }
        if (c.getCategory() != null && r.getCategory().getId() != c.getCategory().getId()) {
            return false;
        }
        if (c.getStatus() != null && r.getStatus() != c.getStatus()) {
            return false;
        }
        if (!isEmpty(c.getColor()) && !contains(r.getColor(), c.getColor().trim())) {
            return false;
        }
        if (!isEmpty(c.getLocation()) && !contains(r.getLocation(), c.getLocation().trim())) {
            return false;
        }
        if (c.getDateFrom() != null && r.getItemDate().isBefore(c.getDateFrom())) {
            return false;
        }
        if (c.getDateTo() != null && r.getItemDate().isAfter(c.getDateTo())) {
            return false;
        }
        if (c.getOwnerId() != null && r.getOwnerId() != c.getOwnerId()) {
            return false;
        }
        return true;
    }

    // true if "text" contains "word" (not case sensitive)
    private static boolean contains(String text, String word) {
        if (text == null) {
            return false;
        }
        return text.toLowerCase().contains(word.toLowerCase());
    }

    private static boolean isEmpty(String s) {
        return s == null || s.trim().isEmpty();
    }
}