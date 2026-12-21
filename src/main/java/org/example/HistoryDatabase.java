package org.example;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class HistoryDatabase {

    public static void insertHistory(List<HistoryEntry> entries) throws SQLException {
        String sql = "INSERT INTO report_history (report_id, changed_by, action, field_name, old_value, new_value) "
                + "VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection con = DbConnection.getConnection()) {
            PreparedStatement ps = con.prepareStatement(sql);
            for (HistoryEntry h : entries) {
                ps.setInt(1, h.getReportId());
                ps.setInt(2, h.getChangedById());
                ps.setString(3, h.getAction());
                ps.setString(4, h.getField());
                ps.setString(5, h.getOldValue());
                ps.setString(6, h.getNewValue());
                ps.executeUpdate();
            }
        }
    }

    public static List<HistoryEntry> loadHistory(int reportId) throws SQLException {
        ArrayList<HistoryEntry> list = new ArrayList<>();
        String sql = "SELECT h.*, u.full_name FROM report_history h "
                + "JOIN users u ON h.changed_by = u.user_id "
                + "WHERE h.report_id = ? ORDER BY h.changed_at DESC, h.history_id DESC";

        try (Connection con = DbConnection.getConnection()) {
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setInt(1, reportId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                LocalDateTime changedAt = null;
                Timestamp time = rs.getTimestamp("changed_at");
                if (time != null) {
                    changedAt = time.toLocalDateTime();
                }
                list.add(new HistoryEntry(
                        rs.getInt("history_id"),
                        rs.getInt("report_id"),
                        rs.getInt("changed_by"),
                        rs.getString("full_name"),
                        rs.getString("action"),
                        rs.getString("field_name"),
                        rs.getString("old_value"),
                        rs.getString("new_value"),
                        changedAt
                ));
            }
        }
        return list;
    }
}