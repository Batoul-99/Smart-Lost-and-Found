package org.example;

import java.sql.*;
import java.util.ArrayList;

public class ClaimDatabase {

    //here we're retrieving id to insert a corresponding record into claim_history.
    public static int insertClaim(Claim claim) throws SQLException {
        String sql = "INSERT INTO claims (found_report_id, lost_report_id, claimant_id, ownership_explanation, identifying_details) VALUES (?, ?, ?, ?, ?)";

        try (Connection con = DbConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql,Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, claim.getFoundReportId());

            if (claim.getLostReportId() == null)
                ps.setNull(2, Types.INTEGER);
            else
                ps.setInt(2, claim.getLostReportId());

            ps.setInt(3, claim.getClaimantId());
            ps.setString(4, claim.getOwnershipExplanation());
            ps.setString(5, claim.getIdentifyingDetails());

            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next())
                    return rs.getInt(1);
            }
        }

        throw new SQLException("Unable to retrieve claim ID.");
    }

    private static Claim readClaim(ResultSet rs) throws SQLException {
        Claim claim = new Claim();

        claim.setId(rs.getInt("claim_id"));
        claim.setFoundReportId(rs.getInt("found_report_id"));

        claim.setLostReportId(rs.getObject("lost_report_id", Integer.class));

        claim.setClaimantId(rs.getInt("claimant_id"));
        claim.setOwnershipExplanation(rs.getString("ownership_explanation"));
        claim.setIdentifyingDetails(rs.getString("identifying_details"));

        claim.setStatus(ClaimStatus.valueOf(rs.getString("status")));

        claim.setReviewerId(rs.getObject("reviewer_id", Integer.class));

        claim.setDecisionReason(rs.getString("decision_reason"));

        Timestamp decisionDate = rs.getTimestamp("decision_date");
        Timestamp createdAt = rs.getTimestamp("created_at");
        Timestamp updatedAt = rs.getTimestamp("updated_at");

        if (decisionDate != null)
            claim.setDecisionDate(decisionDate.toLocalDateTime());

        if (createdAt != null)
            claim.setCreatedAt(createdAt.toLocalDateTime());

        if (updatedAt != null)
            claim.setUpdatedAt(updatedAt.toLocalDateTime());

        claim.setFoundReportTitle(rs.getString("found_title"));
        claim.setClaimantName(rs.getString("claimant_name"));

        return claim;
    }

    public static Claim loadClaim(int claimId) throws SQLException {

        String sql = "SELECT c.*, f.title AS found_title, u.full_name AS claimant_name FROM claims c JOIN item_reports f ON c.found_report_id = f.report_id JOIN users u ON c.claimant_id = u.user_id WHERE c.claim_id = ?";

        try (Connection con = DbConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, claimId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next())
                    return readClaim(rs);
            }
        }
        return null;
    }
    public static ArrayList<Claim> loadUserClaims(int userId) throws SQLException {
        ArrayList<Claim> claims = new ArrayList<>();

        String sql = "SELECT c.*, f.title AS found_title, u.full_name AS claimant_name FROM claims c JOIN item_reports f ON c.found_report_id = f.report_id JOIN users u ON c.claimant_id = u.user_id WHERE c.claimant_id = ? ORDER BY c.created_at DESC";
        try (Connection con = DbConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, userId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Claim claim = readClaim(rs);
                    claims.add(claim);
                }
            }
        }
        return claims;
    }

    public static ArrayList<Claim> loadAllClaims() throws SQLException {
        ArrayList<Claim> claims = new ArrayList<>();

        String sql = "SELECT c.*, f.title AS found_title, u.full_name AS claimant_name FROM claims c JOIN item_reports f ON c.found_report_id = f.report_id JOIN users u ON c.claimant_id = u.user_id ORDER BY c.created_at DESC";
        try (Connection con = DbConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Claim claim = readClaim(rs);
                claims.add(claim);
            }
        }
        return claims;
    }

    public static boolean hasActiveClaim(int claimantId, int foundReportId) throws SQLException {

        String sql = "SELECT claim_id FROM claims WHERE claimant_id = ? AND found_report_id = ? AND status IN ('PENDING', 'UNDER_REVIEW', 'APPROVED')";

        try (Connection con = DbConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, claimantId);
            ps.setInt(2, foundReportId);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }


    public static boolean updateClaimStatus(int claimId, ClaimStatus oldStatus,ClaimStatus newStatus, int reviewerId,String reason) throws SQLException {

        String sql = "UPDATE claims SET status = ?, reviewer_id = ?,decision_date = CURRENT_TIMESTAMP, decision_reason = ? WHERE claim_id = ? AND status = ?";
        try (Connection con = DbConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, newStatus.name());
            ps.setInt(2, reviewerId);
            ps.setString(3, reason);
            ps.setInt(4, claimId);
            ps.setString(5, oldStatus.name());

            int rows = ps.executeUpdate();
            return rows > 0;
        }
    }

    public static void insertHistory(int claimId, ClaimStatus oldStatus,ClaimStatus newStatus, int changedBy,String reason) throws SQLException {

        String sql = "INSERT INTO claim_history(claim_id, old_status, new_status, changed_by, reason) VALUES (?, ?, ?, ?, ?)";

        try (Connection con = DbConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, claimId);

            if (oldStatus == null)
                ps.setNull(2, Types.VARCHAR);
            else
                ps.setString(2, oldStatus.name());
            ps.setString(3, newStatus.name());
            ps.setInt(4, changedBy);
            ps.setString(5, reason);
            ps.executeUpdate();
        }
    }

    public static ArrayList<ClaimHistory> loadHistory(int claimId) throws SQLException {
        ArrayList<ClaimHistory> history = new ArrayList<>();

        String sql = "SELECT * FROM claim_history WHERE claim_id = ? ORDER BY changed_at DESC";

        try (Connection con = DbConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, claimId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    String old = rs.getString("old_status");
                    ClaimStatus oldStatus = null;

                    if (old != null)
                        oldStatus = ClaimStatus.valueOf(old);

                    ClaimHistory h = new ClaimHistory(rs.getInt("claim_history_id"),rs.getInt("claim_id"), oldStatus,ClaimStatus.valueOf(rs.getString("new_status")), rs.getInt("changed_by"), rs.getString("reason"), rs.getTimestamp("changed_at").toLocalDateTime());
                    history.add(h);
                }
            }
        }
        return history;
    }

    public static boolean hasApprovedClaim(int foundReportId) throws SQLException {
        String sql = "SELECT claim_id FROM claims WHERE found_report_id = ? AND status IN ('APPROVED', 'RETURNED')";

        try (Connection con = DbConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, foundReportId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public static void markMatchAsClaimed(int lostReportId, int foundReportId) throws SQLException {

        String sql = "UPDATE match_results SET match_status = 'CLAIMED' WHERE lost_report_id = ? AND found_report_id = ? AND match_status = 'SUGGESTED'";

        try (Connection con = DbConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, lostReportId);
            ps.setInt(2, foundReportId);
            ps.executeUpdate();
        }
    }




}
