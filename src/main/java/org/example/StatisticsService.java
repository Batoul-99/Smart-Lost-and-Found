package org.example;

import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.TreeMap;

// calculates the dashboard numbers from a list of reports and a list of claims
// (it does not touch the database or the interface, so it can run in a background thread)
public class StatisticsService {

    public static Statistics calculate(List<ItemReport> reports, List<Claim> claims) {
        Statistics stats = new Statistics();
        DateTimeFormatter monthFormat = DateTimeFormatter.ofPattern("yyyy-MM");

        // ---------- reports ----------
        HashSet<Integer> reportIds = new HashSet<>();
        int lost = 0;
        int found = 0;
        int returned = 0;

        for (ItemReport r : reports) {
            reportIds.add(r.getId());
            String month = "unknown";
            if (r.getCreatedAt() != null) {
                month = r.getCreatedAt().format(monthFormat);
            }

            if (r.getType() == ReportType.LOST) {
                lost++;
                addOne(stats.getLostPerCategory(), r.getCategoryName());
                addOne(stats.getLostPerMonth(), month);
            } else {
                found++;
                addOne(stats.getFoundPerCategory(), r.getCategoryName());
                addOne(stats.getFoundPerMonth(), month);
                if (r.getStatus() == ReportStatus.RETURNED) {
                    returned++;
                }
            }
        }
        stats.setLostCount(lost);
        stats.setFoundCount(found);
        stats.setReturnedCount(returned);

        // ---------- claims (only the ones on the reports above, so the filters also apply to claims) ----------
        int total = 0;
        int open = 0;
        for (Claim c : claims) {
            if (!reportIds.contains(c.getFoundReportId())) {
                continue;
            }
            total++;
            if (c.getStatus() == ClaimStatus.PENDING || c.getStatus() == ClaimStatus.UNDER_REVIEW) {
                open++;
            }
            int old = stats.getClaimsPerStatus().get(c.getStatus());
            stats.getClaimsPerStatus().put(c.getStatus(), old + 1);
        }
        stats.setTotalClaims(total);
        stats.setOpenClaims(open);

        return stats;
    }

    // all the months that appear in lost or found reports, sorted (used by the line chart)
    public static ArrayList<String> allMonths(Statistics stats) {
        TreeMap<String, Integer> months = new TreeMap<>();
        months.putAll(stats.getLostPerMonth());
        months.putAll(stats.getFoundPerMonth());
        return new ArrayList<>(months.keySet());
    }

    // all the categories that appear in lost or found reports, sorted (used by the bar chart)
    public static ArrayList<String> allCategories(Statistics stats) {
        TreeMap<String, Integer> categories = new TreeMap<>();
        categories.putAll(stats.getLostPerCategory());
        categories.putAll(stats.getFoundPerCategory());
        return new ArrayList<>(categories.keySet());
    }

    private static void addOne(TreeMap<String, Integer> map, String key) {
        if (map.containsKey(key)) {
            map.put(key, map.get(key) + 1);
        } else {
            map.put(key, 1);
        }
    }
}
