package org.example;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class MatchDatabase {

    public static void saveMatch(MatchResult match) throws SQLException {

        String sql = "INSERT INTO match_results (lost_report_id, found_report_id, score, score_details) VALUES (?, ?, ?, ?) ON DUPLICATE KEY UPDATE score = ?, score_details = ?, calculated_at = CURRENT_TIMESTAMP";
        try (Connection con = DbConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, match.getLostReportId());
            ps.setInt(2, match.getFoundReportId());
            ps.setDouble(3, match.getScore());
            ps.setString(4, match.getScoreDetails());

            //values if exist to update
            //ON DUPLICATE KEY UPDATE is a predefined MySQL syntax to update if the lost and found already exist.
            ps.setDouble(5, match.getScore());
            ps.setString(6, match.getScoreDetails());

            ps.executeUpdate();
        }
    }

    public static void saveMatches(List<MatchResult> matches) throws SQLException {
        for (MatchResult match : matches) {
            saveMatch(match);
        }
    }


    private static MatchResult readMatch(ResultSet rs) throws SQLException {
        MatchResult match = new MatchResult();

        match.setId(rs.getInt("match_id"));
        match.setLostReportId(rs.getInt("lost_report_id"));
        match.setFoundReportId(rs.getInt("found_report_id"));
        match.setScore(rs.getDouble("score"));
        match.setScoreDetails(rs.getString("score_details"));
        match.setStatus(MatchStatus.valueOf(rs.getString("match_status")));

        Timestamp time = rs.getTimestamp("calculated_at");

        if (time != null)
            match.setCalculatedAt(time.toLocalDateTime());

        return match;
    }

    public static ArrayList<MatchResult> loadMatches(int lostReportId) throws SQLException {

        ArrayList<MatchResult> matches = new ArrayList<>();
        String sql = "SELECT m.*, f.title AS found_title FROM match_results m JOIN item_reports f ON m.found_report_id = f.report_id WHERE m.lost_report_id = ? AND m.match_status = 'SUGGESTED' AND f.status = 'OPEN' AND m.score>=40 ORDER BY m.score DESC";

        try (Connection con = DbConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, lostReportId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    MatchResult match = readMatch(rs);
                    match.setFoundReportTitle(rs.getString("found_title"));
                    matches.add(match);
                }
            }
        }

        return matches;
    }

    public static MatchResult loadMatch(int matchId) throws SQLException {
        String sql = "SELECT * FROM match_results WHERE match_id = ?";
        try (Connection con = DbConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, matchId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next())
                    return readMatch(rs);
            }
        }
        return null;
    }

    public static boolean updateMatchStatus(int matchId, MatchStatus status) throws SQLException {
        if (status != MatchStatus.NOT_A_MATCH && status != MatchStatus.CLAIMED) {
            return false;
        }
        String sql = "UPDATE match_results SET match_status = ? WHERE match_id = ? AND match_status = 'SUGGESTED'";

        try (Connection con = DbConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, status.name());
            ps.setInt(2, matchId);

            int rows = ps.executeUpdate();

            return rows > 0;
        }
    }
}
