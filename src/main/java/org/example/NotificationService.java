package org.example;

import javafx.application.Platform;
import javafx.beans.property.IntegerProperty;
import javafx.beans.property.SimpleIntegerProperty;

import java.sql.SQLException;
import java.util.ArrayList;

public class NotificationService {
    public static final IntegerProperty notificationChanges = new SimpleIntegerProperty(0);

    // Creating new notificationnn
    public static void sendNotification(int userId, NotificationType type, String message, Integer relatedReportId, Integer relatedClaimId) throws SQLException {
        if (type == null || message == null || message.trim().isEmpty())
            return;

        message = message.trim();

        // Max message length in db is 255
        if (message.length() > 255)
            message = message.substring(0, 255);

        Notification notification = new Notification(userId, type, message, relatedReportId, relatedClaimId);
        NotificationDatabase.insertNotification(notification);
        Platform.runLater(() -> {
            notificationChanges.set(notificationChanges.get() + 1);
        });
    }


    // Retrieve notifications for the logged-in user
    public static ArrayList<Notification> loadMyNotifications() throws SQLException {
        User user = Session.getUser();
        if (user == null)
            throw new SecurityException("Please log in first.");

        return NotificationDatabase.loadNotifications(user.getId());
    }


    // Mark a notification as read
    public static boolean markAsRead(int notificationId) throws SQLException {
        User user = Session.getUser();

        if (user == null)
            throw new SecurityException("Please log in first.");

        return NotificationDatabase.markAsRead(notificationId, user.getId());
    }


    // Mark all notifications as read
    public static void markAllAsRead() throws SQLException {
        User user = Session.getUser();

        if (user == null)
            throw new SecurityException("Please log in first.");

        NotificationDatabase.markAllAsRead(user.getId());
    }


    // Count nb of unread notifications
    public static int countUnread() throws SQLException {
        User user = Session.getUser();

        if (user == null)
            throw new SecurityException("Please log in first.");

        return NotificationDatabase.countUnread(user.getId());
    }

    // Send a notification for a potential match
    public static synchronized void notifyMatch(ItemReport lost, MatchResult match) throws SQLException {
        if (match.getScore() < 40 || match.getStatus() != MatchStatus.SUGGESTED)
            return;

        int userId = lost.getOwnerId();

        // Prevent duplicate notifications
        if (NotificationDatabase.hasMatchNotification(
                userId, lost.getId(), match.getFoundReportId()))
            return;

        String message = "Potential match for lost report #" + lost.getId() +": " + lost.getTitle() +" may match " + match.getFoundReportTitle() +" (Score: " + match.getScore() + "%).";
        sendNotification(userId, NotificationType.MATCH, message, match.getFoundReportId(), null);
    }

    // Retrieve recent activities for the logged-in user
    public static ArrayList<String> loadMyRecentActivity() throws SQLException {
        User user = Session.getUser();
        if (user == null)
            throw new SecurityException("Please log in first.");

        return NotificationDatabase.loadRecentActivity(user.getId());
    }


}
