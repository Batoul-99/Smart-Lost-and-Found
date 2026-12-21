package org.example;

import java.sql.*;
import java.util.ArrayList;

public class NotificationDatabase {

    //Insert a new notification
    public static void insertNotification(Notification notification) throws SQLException {

        String sql = "INSERT INTO notifications (user_id, type, message, related_report_id, related_claim_id) VALUES (?, ?, ?, ?, ?)";

        try (Connection con = DbConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, notification.getUserId());
            ps.setString(2, notification.getType().name());
            ps.setString(3, notification.getMessage());

            if (notification.getRelatedReportId() == null)
                ps.setNull(4, Types.INTEGER);
            else
                ps.setInt(4, notification.getRelatedReportId());

            if (notification.getRelatedClaimId() == null)
                ps.setNull(5, Types.INTEGER);
            else
                ps.setInt(5, notification.getRelatedClaimId());

            ps.executeUpdate();
        }
    }


    // hone I am turning a ResultSet record into a Notification object
    private static Notification readNotification(ResultSet rs) throws SQLException {
        Notification notification = new Notification();

        notification.setId(rs.getInt("notification_id"));
        notification.setUserId(rs.getInt("user_id"));
        notification.setType(NotificationType.valueOf(rs.getString("type")));
        notification.setMessage(rs.getString("message"));
        notification.setRelatedReportId(rs.getObject("related_report_id", Integer.class));
        notification.setRelatedClaimId(rs.getObject("related_claim_id", Integer.class));
        notification.setRead(rs.getBoolean("is_read"));
        Timestamp createdAt = rs.getTimestamp("created_at");

        if (createdAt != null)
            notification.setCreatedAt(createdAt.toLocalDateTime());

        return notification;
    }


    // Retrieve all notifications of a specific  user
    public static ArrayList<Notification> loadNotifications(int userId) throws SQLException {
        ArrayList<Notification> notifications = new ArrayList<>();
        String sql = "SELECT * FROM notifications WHERE user_id = ? ORDER BY created_at DESC, notification_id DESC";
        try (Connection con = DbConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Notification notification = readNotification(rs);
                    notifications.add(notification);
                }
            }
        }
        return notifications;
    }


    //Mark a specific notification as read , this read one notification
    public static boolean markAsRead(int notificationId, int userId) throws SQLException {
        //WHERE notification_id = ? AND user_id = ?
        //prevents one user from marking another user's notification as read
        String sql = "UPDATE notifications SET is_read = TRUE WHERE notification_id = ? AND user_id = ? AND is_read = FALSE";

        try (Connection con = DbConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, notificationId);
            ps.setInt(2, userId);
            return ps.executeUpdate() > 0;
        }
    }


    // Mark all notifications of a user as read , read all notifications
    public static void markAllAsRead(int userId) throws SQLException {
        String sql = "UPDATE notifications SET is_read = TRUE WHERE user_id = ? AND is_read = FALSE";

        try (Connection con = DbConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.executeUpdate();
        }
    }


    // Count unread notifications to display nb of not. unread
    public static int countUnread(int userId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM notifications WHERE user_id = ? AND is_read = FALSE";

        try (Connection con = DbConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, userId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next())
                    return rs.getInt(1);
            }
        }

        return 0;
    }

    // Check if a notification was already sent for this match
    public static boolean hasMatchNotification(int userId, int lostReportId, int foundReportId) throws SQLException {
        String sql = "SELECT notification_id FROM notifications WHERE user_id = ? AND type = 'MATCH' AND related_report_id = ? AND message LIKE ?";

        try (Connection con = DbConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setInt(2, foundReportId);
            ps.setString(3, "Potential match for lost report #" + lostReportId + ":%");

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    // Retrieve recent activities for the user's reports and claims
    public static ArrayList<String> loadRecentActivity(int userId) throws SQLException {
        ArrayList<String> activities = new ArrayList<>();

        String sql =
                "SELECT r.title AS title, " +
                        "'Report' AS activity_type, " +
                        "CASE " +
                        "WHEN h.action = 'CREATED' THEN 'Report created' " +
                        "WHEN h.action = 'STATUS_CHANGED' THEN CONCAT('Status changed to ', h.new_value) " +
                        "ELSE CONCAT('Report updated: ', COALESCE(h.field_name, 'Details')) " +
                        "END AS activity, " +
                        "h.changed_at AS activity_date " +
                        "FROM report_history h " +
                        "JOIN item_reports r ON h.report_id = r.report_id " +
                        "WHERE r.owner_id = ? " +

                        "UNION ALL " +

                        "SELECT r.title AS title, " +
                        "'Claim' AS activity_type, " +
                        "CASE " +
                        "WHEN h.old_status IS NULL THEN 'Claim submitted' " +
                        "ELSE CONCAT('Claim status changed to ', h.new_status) " +
                        "END AS activity, " +
                        "h.changed_at AS activity_date " +
                        "FROM claim_history h " +
                        "JOIN claims c ON h.claim_id = c.claim_id " +
                        "JOIN item_reports r ON c.found_report_id = r.report_id " +
                        "WHERE c.claimant_id = ? " +

                        "ORDER BY activity_date DESC LIMIT 50";

        try (Connection con = DbConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setInt(2, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    String activity = rs.getString("activity_type") + " | " +rs.getString("title") +"\n" + rs.getString("activity") +"\nDate: " + rs.getTimestamp("activity_date");
                    activities.add(activity);
                }
            }
        }
        return activities;
    }

}
