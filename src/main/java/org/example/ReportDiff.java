package org.example;

import java.util.ArrayList;
import java.util.List;

// compares the report before and after editing -> one history line for each changed field
public class ReportDiff {

    public static List<HistoryEntry> compare(ItemReport before, ItemReport after, int userId) {
        ArrayList<HistoryEntry> changes = new ArrayList<>();
        int id = before.getId();

        check(changes, id, userId, "Title", before.getTitle(), after.getTitle());
        check(changes, id, userId, "Category", before.getCategoryName(), after.getCategoryName());
        check(changes, id, userId, "Description", before.getDescription(), after.getDescription());
        check(changes, id, userId, "Color", before.getColor(), after.getColor());
        check(changes, id, userId, "Brand", before.getBrand(), after.getBrand());
        check(changes, id, userId, "Distinguishing features", before.getFeatures(), after.getFeatures());
        check(changes, id, userId, before.getDateLabel(),
                String.valueOf(before.getItemDate()), String.valueOf(after.getItemDate()));
        check(changes, id, userId, "Location", before.getLocation(), after.getLocation());

        if (before instanceof FoundReport && after instanceof FoundReport) {
            FoundReport oldFound = (FoundReport) before;
            FoundReport newFound = (FoundReport) after;
            check(changes, id, userId, "Currently held at", oldFound.getHeldAt(), newFound.getHeldAt());
        }

        if (!same(before.getPhotoPath(), after.getPhotoPath())) {
            changes.add(new HistoryEntry(id, userId, "PHOTO_CHANGED", "Photo", null, null));
        }
        // we don't save the private value itself in the history
        if (!same(before.getPrivateDetails(), after.getPrivateDetails())) {
            changes.add(new HistoryEntry(id, userId, "UPDATED", "Private details", "(hidden)", "(hidden)"));
        }
        return changes;
    }

    private static void check(List<HistoryEntry> changes, int reportId, int userId,
                              String field, String oldValue, String newValue) {
        if (!same(oldValue, newValue)) {
            changes.add(new HistoryEntry(reportId, userId, "UPDATED", field, oldValue, newValue));
        }
    }

    // true if the two texts are equal (also works when one of them is null)
    private static boolean same(String a, String b) {
        if (a == null) {
            return b == null;
        }
        return a.equals(b);
    }
}