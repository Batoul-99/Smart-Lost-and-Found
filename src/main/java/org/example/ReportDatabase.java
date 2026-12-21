package org.example;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;

public class ReportDatabase {

    // report + its category + the name of the person who created it
    private static final String SELECT_REPORT = "SELECT r.*, c.name AS category_name, "
            + "c.description AS category_description, u.full_name AS owner_name "
            + "FROM item_reports r "
            + "JOIN categories c ON r.category_id = c.category_id "
            + "JOIN users u ON r.owner_id = u.user_id ";

    public static ObservableList<ItemReport> loadReports() throws SQLException {
        ObservableList<ItemReport> reports = FXCollections.observableArrayList();
        String sql = SELECT_REPORT + "ORDER BY r.created_at DESC";

        try (Connection con = DbConnection.getConnection()) {
            Statement st = con.createStatement();
            ResultSet rs = st.executeQuery(sql);
            while (rs.next()) {
                reports.add(readReport(rs));
            }
        }
        return reports;
    }

    public static ItemReport loadReport(int reportId) throws SQLException {
        String sql = SELECT_REPORT + "WHERE r.report_id = ?";

        try (Connection con = DbConnection.getConnection()) {
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setInt(1, reportId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return readReport(rs);
            }
        }
        return null;
    }

    // inserts the report and returns its new id
    public static int insertReport(ItemReport r) throws SQLException {
        String sql = "INSERT INTO item_reports (report_type, owner_id, category_id, title, description, color, "
                + "brand, distinguishing_features, item_date, location_description, held_at, photo_path, "
                + "private_details, status) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection con = DbConnection.getConnection()) {
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setString(1, r.getType().name());
            ps.setInt(2, r.getOwnerId());
            ps.setInt(3, r.getCategory().getId());
            ps.setString(4, r.getTitle());
            ps.setString(5, r.getDescription());
            ps.setString(6, r.getColor());
            ps.setString(7, r.getBrand());
            ps.setString(8, r.getFeatures());
            ps.setDate(9, Date.valueOf(r.getItemDate()));
            ps.setString(10, r.getLocation());
            ps.setString(11, getHeldAt(r));
            ps.setString(12, r.getPhotoPath());
            ps.setString(13, r.getPrivateDetails());
            ps.setString(14, r.getStatus().name());
            ps.executeUpdate();

            // the id that MySQL gave to the new row
            Statement st = con.createStatement();
            ResultSet rs = st.executeQuery("SELECT LAST_INSERT_ID()");
            rs.next();
            return rs.getInt(1);
        }
    }

    public static void updateReport(ItemReport r) throws SQLException {
        String sql = "UPDATE item_reports SET category_id = ?, title = ?, description = ?, color = ?, brand = ?, "
                + "distinguishing_features = ?, item_date = ?, location_description = ?, held_at = ?, "
                + "photo_path = ?, private_details = ? WHERE report_id = ?";

        try (Connection con = DbConnection.getConnection()) {
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setInt(1, r.getCategory().getId());
            ps.setString(2, r.getTitle());
            ps.setString(3, r.getDescription());
            ps.setString(4, r.getColor());
            ps.setString(5, r.getBrand());
            ps.setString(6, r.getFeatures());
            ps.setDate(7, Date.valueOf(r.getItemDate()));
            ps.setString(8, r.getLocation());
            ps.setString(9, getHeldAt(r));
            ps.setString(10, r.getPhotoPath());
            ps.setString(11, r.getPrivateDetails());
            ps.setInt(12, r.getId());
            ps.executeUpdate();
        }
    }

    public static void updateStatus(int reportId, ReportStatus status) throws SQLException {
        String sql = "UPDATE item_reports SET status = ? WHERE report_id = ?";

        try (Connection con = DbConnection.getConnection()) {
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setString(1, status.name());
            ps.setInt(2, reportId);
            ps.executeUpdate();
        }
    }

    public static void deleteReport(int reportId) throws SQLException {
        String sql = "DELETE FROM item_reports WHERE report_id = ?";

        try (Connection con = DbConnection.getConnection()) {
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setInt(1, reportId);
            ps.executeUpdate();
        }
    }

    // creates a LostReport or a FoundReport depending on the report_type column
    private static ItemReport readReport(ResultSet rs) throws SQLException {
        ItemReport r;
        if (rs.getString("report_type").equals("FOUND")) {
            FoundReport found = new FoundReport();
            found.setHeldAt(rs.getString("held_at"));
            r = found;
        } else {
            r = new LostReport();
        }

        r.setId(rs.getInt("report_id"));
        r.setOwnerId(rs.getInt("owner_id"));
        r.setOwnerName(rs.getString("owner_name"));
        r.setCategory(new Category(
                rs.getInt("category_id"),
                rs.getString("category_name"),
                rs.getString("category_description")
        ));
        r.setTitle(rs.getString("title"));
        r.setDescription(rs.getString("description"));
        r.setColor(rs.getString("color"));
        r.setBrand(rs.getString("brand"));
        r.setFeatures(rs.getString("distinguishing_features"));
        r.setItemDate(rs.getDate("item_date").toLocalDate());
        r.setLocation(rs.getString("location_description"));
        r.setPhotoPath(rs.getString("photo_path"));
        r.setPrivateDetails(rs.getString("private_details"));
        r.setStatus(ReportStatus.valueOf(rs.getString("status")));

        Timestamp created = rs.getTimestamp("created_at");
        if (created != null) {
            r.setCreatedAt(created.toLocalDateTime());
        }
        Timestamp updated = rs.getTimestamp("updated_at");
        if (updated != null) {
            r.setUpdatedAt(updated.toLocalDateTime());
        }
        return r;
    }

    private static String getHeldAt(ItemReport r) {
        if (r instanceof FoundReport) {
            FoundReport found = (FoundReport) r;
            return found.getHeldAt();
        }
        return null;
    }
}