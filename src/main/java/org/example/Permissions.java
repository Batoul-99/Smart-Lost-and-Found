package org.example;

import java.util.ArrayList;
import java.util.List;

// USER  -> can edit / delete / close only his own OPEN reports
// ADMIN -> can do everything
public class Permissions {

    public static boolean isOwner(User user, ItemReport report) {
        return user != null && report != null && report.getOwnerId() == user.getId();
    }

    public static boolean canEdit(User user, ItemReport report) {
        if (user == null || report == null) {
            return false;
        }
        if (user.isAdmin()) {
            return true;
        }
        return isOwner(user, report) && report.getStatus() == ReportStatus.OPEN;
    }

    public static boolean canDelete(User user, ItemReport report) {
        return canEdit(user, report);
    }

    public static boolean canSeePrivateDetails(User user, ItemReport report) {
        if (user == null) {
            return false;
        }
        return user.isAdmin() || isOwner(user, report);
    }

    // the statuses that this user can choose for this report
    public static List<ReportStatus> allowedStatuses(User user, ItemReport report) {
        List<ReportStatus> list = new ArrayList<>();
        if (user == null || report == null) {
            return list;
        }
        if (user.isAdmin()) {
            for (ReportStatus s : ReportStatus.values()) {
                if (s != report.getStatus()) {
                    list.add(s);
                }
            }
        } else if (isOwner(user, report) && report.getStatus() == ReportStatus.OPEN) {
            list.add(ReportStatus.RESOLVED);
            list.add(ReportStatus.RETURNED);
            list.add(ReportStatus.CLOSED);
        }
        return list;
    }
}
