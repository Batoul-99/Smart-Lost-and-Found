package org.example;

import java.sql.SQLException;
import java.time.temporal.ChronoUnit;
import java.util.*;

public class MatchingService {
    //helper functions
    //HashSet because it does not allow duplicate elements
    private static Set<String> getWords(String text) {
        Set<String> words = new HashSet<>();
        if (text == null || text.trim().isEmpty())
            return words;

        String[] tokens = text.toLowerCase(Locale.ROOT).split("[^\\p{L}\\p{N}]+");
        for (String word : tokens) {
            if (!word.isEmpty()) {
                words.add(word);
            }
        }
        return words;
    }

    private static double textSimilarity(String text1 , String text2){
        Set<String> words1 = getWords(text1);
        Set<String> words2 = getWords(text2);
        if(words1.isEmpty() || words2.isEmpty())
            return 0;

        //here we're getting Intersection(common words)
        Set<String> common = new HashSet<>(words1);
        common.retainAll(words2);
        //retainAll a predefined Java collection method that keeps only the elements that also exist in another collection

        //here union all words
        Set<String> all = new HashSet<>(words1);
        all.addAll(words2);

        return (double) common.size()/all.size();
    }

    private static String safeText(String text) {
        if (text == null) {
            return "";
        }
        return text;
    }

    private static boolean sameText(String text1,String text2) {
        if (text1 == null || text2 == null)
            return false;

        if (text1.trim().isEmpty() ||text2.trim().isEmpty())
            return false;
        return text1.trim().equalsIgnoreCase(text2.trim());
    }


    //Compare functions

    //First we're comparing category ids
    private static double compareCategory(ItemReport lost , ItemReport found){

        //Why ItemReport instead of LostReport and FoundReport?
        //Because both inherit from ItemReport
        //advantage of polymorphism and the common getters defined in the parent class.

        if (lost.getCategory() == null || found.getCategory() ==null)
            return 0;
        if(lost.getCategory().getId() == found.getCategory().getId())
            return 1;

        return 0;
    }

    private static double compareDescription(ItemReport lost, ItemReport found) {
        String text1 = safeText(lost.getTitle()) + " " + safeText(lost.getDescription());
        String text2 = safeText(found.getTitle()) + " " + safeText(found.getDescription());
        //I include title because some important info are included in Title
        return textSimilarity(text1, text2);
    }

    //Now comparing colorAndBrand
    private static double compareColorAndBrand(ItemReport lost,ItemReport found) {
        double score = 0;
        if (sameText(lost.getColor(), found.getColor())) {
            score += 0.5;
        }
        if (sameText(lost.getBrand(), found.getBrand())) {
            score += 0.5;
        }
        return score;
    }

    //Now comparing Dates
    //same day ->1 , 1-2days->0.9 , 3-5days->0.7,6-7days->0.5 , 8-14days->0.2 , more than 14days ->0
    private static double compareDates(ItemReport lost, ItemReport found) {
        if (lost.getItemDate() == null || found.getItemDate() == null) {
            return 0;
        }

        //ChronoUnit is a predefined Java enum
        //It represent different units of time SECONDS , MINUTES ,HOURS , DAYS...
        //.between() gets difference according to assigned value here it is DAYS
        long days = Math.abs(ChronoUnit.DAYS.between(lost.getItemDate(), found.getItemDate()));
        if (days == 0)
            return 1.0;

        else if (days <= 2)
            return 0.9;

        else if (days <= 5)
            return 0.7;

        else if (days <= 7)
            return 0.5;

        else if (days <= 14)
            return 0.2;

        else
            return 0;
    }
    //Compare Location
    private static double compareLocation(ItemReport lost,ItemReport found) {
        return textSimilarity(lost.getLocation(), found.getLocation());
    }


    //FINALLY OVERALL calculateMatch ->hyde Compares one lost report with one found report
    public static MatchResult calculateMatch(ItemReport lost,ItemReport found) {
        if (lost.getType() != ReportType.LOST || found.getType() != ReportType.FOUND) {
            throw new IllegalArgumentException(
                    "A match requires a lost and a found report");
        }

        double category = compareCategory(lost, found) * 35;
        double description = compareDescription(lost, found) * 25;
        double colorBrand = compareColorAndBrand(lost, found) * 15;
        double date = compareDates(lost, found) * 15;
        double location = compareLocation(lost, found) * 10;

        double score = category + description + colorBrand + date + location;

        // Round to two decimal places
        score = Math.round(score * 100.0) / 100.0;

        //%s String , %d Integer, %f floating-point number, %.2f Floating-point number with 2 decimal places
        //Locale.ROOT language-independent formatting
        String details = String.format(Locale.ROOT,
                "Category: %.2f/35 | Description: %.2f/25 | " +
                        "Color/Brand: %.2f/15 | Date: %.2f/15 | " +
                        "Location: %.2f/10",
                category, description, colorBrand, date, location
        );

        MatchResult result = new MatchResult(lost.getId(), found.getId(),score,details);
        result.setCalculatedAt(java.time.LocalDateTime.now());
        return result;
    }

    //to check if logged-in user allowed to manage matches
    public static boolean canManageMatches(User user, ItemReport lost) {
        if (user == null || lost == null)
            return false;

        if (lost.getType() != ReportType.LOST ||lost.getStatus() != ReportStatus.OPEN)
            return false;

        return Permissions.isOwner(user, lost) || user.isAdmin();
    }

    //Compares one lost report with all available found reports and ranks the results
    public static ArrayList<MatchResult> findMatches(ItemReport lost) throws SQLException {
        ArrayList<MatchResult> matches = new ArrayList<>();

        // checking lost report
        if (lost == null || lost.getType() != ReportType.LOST ||lost.getStatus() != ReportStatus.OPEN) {
            return matches;
        }

        // Retrieving all reports from database
        for (ItemReport report : ReportDatabase.loadReports()) {
            // Only compare with opened found items
            if (report.getType() == ReportType.FOUND && report.getStatus() == ReportStatus.OPEN) {
                MatchResult result = calculateMatch(lost, report);
                matches.add(result);
            }
        }
        // Sort matches from highest to lowest score
        matches.sort((m1, m2) ->
                Double.compare(m2.getScore(), m1.getScore())
        );
        return matches;
    }

    public static ArrayList<MatchResult> refreshMatches(ItemReport lost) throws SQLException {
        if (!canManageMatches(Session.getUser(), lost)) {
            throw new SecurityException("You cannot manage these matches.");
        }

        if (lost == null || lost.getType() != ReportType.LOST ||lost.getStatus() != ReportStatus.OPEN) {
            return new ArrayList<>();
        }

        // calculating possible matches
        ArrayList<MatchResult> matches = findMatches(lost);

        // Insert or update matches in ddb
        MatchDatabase.saveMatches(matches);

        // Retrieve saved suggested matches
        ArrayList<MatchResult> savedMatches =MatchDatabase.loadMatches(lost.getId());

        //notifications for potential matches
        for (MatchResult match : savedMatches) {
            NotificationService.notifyMatch(lost, match);
        }
        return savedMatches;
    }

    //mark  a match as not a match
    public static boolean dismissMatch(int matchId) throws SQLException {
        MatchResult match = MatchDatabase.loadMatch(matchId);
        if (match == null)
            return false;

        ItemReport lost = ReportDatabase.loadReport(match.getLostReportId());

        if (!canManageMatches(Session.getUser(), lost))
            return false;

        return MatchDatabase.updateMatchStatus(matchId, MatchStatus.NOT_A_MATCH);
    }

    // Recalculate matches without requiring a manual search
    private static void recalculateMatches(ItemReport lost) throws SQLException {

        if (lost == null || lost.getType() != ReportType.LOST ||lost.getStatus() != ReportStatus.OPEN)
            return;

        ArrayList<MatchResult> matches = findMatches(lost);
        MatchDatabase.saveMatches(matches);

        ArrayList<MatchResult> savedMatches = MatchDatabase.loadMatches(lost.getId());

        // Notify owners about potential matches
        for (MatchResult match : savedMatches) {
            NotificationService.notifyMatch(lost, match);
        }
    }


    // Refresh matches affected by a report
    private static void refreshAffectedMatches(int reportId) throws SQLException {
        ItemReport report = ReportDatabase.loadReport(reportId);
        if (report == null)
            return;

        // If a lost report was edited
        if (report.getType() == ReportType.LOST) {
            recalculateMatches(report);
        }

        // If a found report was created or edited
        else if (report.getType() == ReportType.FOUND) {
            for (ItemReport lost : ReportDatabase.loadReports()) {
                if (lost.getType() == ReportType.LOST &&
                        lost.getStatus() == ReportStatus.OPEN) {

                    recalculateMatches(lost);
                }
            }
        }
    }


    // Execute automatic matching in a background thread
    public static void refreshMatchesInBackground(int reportId) {
        Runnable job = () -> {
            try {
                refreshAffectedMatches(reportId);

            } catch (SQLException e) {
                javafx.application.Platform.runLater(() -> {
                    Dialogs.dbError(e);
                });
            }
        };

        Thread thread = new Thread(job);
        thread.setDaemon(true);
        thread.start();
    }


}
