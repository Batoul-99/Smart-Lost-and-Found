package org.example;

import java.sql.SQLException;
import java.util.ArrayList;

public class ClaimService {

    // hone submitting a new claim
    public static String submitClaim(int foundReportId, Integer lostReportId, String explanation, String details) throws SQLException {
        User user = Session.getUser();

        if (user == null)
            return "Please log in first.";

        ItemReport found = ReportDatabase.loadReport(foundReportId);
        if (found == null)
            return "Report does not exist.";

        if (found.getType() != ReportType.FOUND || found.getStatus() != ReportStatus.OPEN)
            return "This found item is no longer available.";

        if (Permissions.isOwner(user, found))
            return "You cannot claim your own found item.";

        if (explanation == null || explanation.trim().isEmpty())
            return "Please provide an ownership explanation.";

        //checking lost report iza given
        if (lostReportId != null) {
            ItemReport lost = ReportDatabase.loadReport(lostReportId);

            if (lost == null || lost.getType() != ReportType.LOST || lost.getStatus() != ReportStatus.OPEN)
                return "Invalid lost report.";

            if (!Permissions.isOwner(user, lost))
                return "This lost report does not belong to you.";
        }

        // Check if the user already submitted a claim
        if (ClaimDatabase.hasActiveClaim(user.getId(), foundReportId))
            return "You already have an active claim for this item.";

        Claim claim = new Claim(foundReportId, lostReportId, user.getId(), explanation.trim(), details);
        int id = ClaimDatabase.insertClaim(claim);
        claim.setId(id);

        // Insert initial claim status into history
        ClaimDatabase.insertHistory(id, null, ClaimStatus.PENDING, user.getId(), "Claim submitted");
        // Update related match
        if (lostReportId != null) {
            ClaimDatabase.markMatchAsClaimed(lostReportId, foundReportId);
        }

        //notify the claimant
        NotificationService.sendNotification(user.getId(), NotificationType.CLAIM, "Your claim for " + found.getTitle() + " has been submitted successfully.", foundReportId, id);
        return null;
    }


    // Retrieve claims for the  logged-in user
    public static ArrayList<Claim> loadMyClaims() throws SQLException {
        User user = Session.getUser();

        if (user == null)
            throw new SecurityException("Please log in first.");

        return ClaimDatabase.loadUserClaims(user.getId());
    }


    // Retrieve all claims (administrator only)!!!
    public static ArrayList<Claim> loadAllClaims() throws SQLException {
        User user = Session.getUser();

        if (user == null || !user.isAdmin())
            throw new SecurityException("Only administrators can review claims.");

        return ClaimDatabase.loadAllClaims();
    }


    // Check if the user can view private claim information
    public static boolean canViewClaim(User user, Claim claim) {
        if (user == null || claim == null)
            return false;

        return user.isAdmin() || user.getId() == claim.getClaimantId();
    }


    // Retrieve a specific claim with authorization
    public static Claim getClaim(int claimId) throws SQLException {
        Claim claim = ClaimDatabase.loadClaim(claimId);

        if (!canViewClaim(Session.getUser(), claim))
            throw new SecurityException("You cannot view this claim.");

        return claim;
    }


    // Check if new status is valid or not
    public static boolean canChangeStatus(ClaimStatus oldStatus, ClaimStatus newStatus) {
        if (oldStatus == ClaimStatus.PENDING)
            return newStatus == ClaimStatus.UNDER_REVIEW;

        else if (oldStatus == ClaimStatus.UNDER_REVIEW)
            return newStatus == ClaimStatus.APPROVED || newStatus == ClaimStatus.REJECTED;

        else if (oldStatus == ClaimStatus.APPROVED)
            return newStatus == ClaimStatus.RETURNED;

        return false;
    }

    // Review a claim (administrator only)
    public static synchronized String reviewClaim(int claimId, ClaimStatus newStatus, String reason) throws SQLException {
        User user = Session.getUser();

        if (user == null || !user.isAdmin())
            return "Only administrators can review claims.";

        Claim claim = ClaimDatabase.loadClaim(claimId);
        if (claim == null)
            return "Claim does not exist.";

        ClaimStatus oldStatus = claim.getStatus();

        //hone we used canChangeStatus to check  iza valid or not l status
        if (!canChangeStatus(oldStatus, newStatus))
            return "Invalid claim status transition.";

        // Reason is required when approving or rejecting
        if (newStatus == ClaimStatus.APPROVED || newStatus == ClaimStatus.REJECTED) {
            if (reason == null || reason.trim().isEmpty())
                return "Please provide a decision reason.";
        }

        if (reason != null && reason.length() > 255)
            return "Decision reason is too long.";

        ItemReport found = ReportDatabase.loadReport(claim.getFoundReportId());
        if (newStatus == ClaimStatus.APPROVED || newStatus == ClaimStatus.RETURNED) {
            if (found == null || found.getStatus() != ReportStatus.OPEN)
                return "The found report is no longer open.";
        }

        // Prevent approving multiple claims for the same item
        if (newStatus == ClaimStatus.APPROVED) {

            if (ClaimDatabase.hasApprovedClaim(claim.getFoundReportId()))
                return "Another claim has already been approved for this item.";
        }

        // Updating claim status
        boolean success = ClaimDatabase.updateClaimStatus(claimId, oldStatus, newStatus, user.getId(), reason);
        if (!success)
            return "Unable to update claim status.";

        // Record status change in claim history
        ClaimDatabase.insertHistory(claimId, oldStatus, newStatus, user.getId(), reason);

        // Update related reports when the item is returned
        if (newStatus == ClaimStatus.RETURNED) {
            String error = ReportService.changeStatus(found, ReportStatus.RETURNED);

            if (error != null)
                return error;

            // Update the lost report
            if (claim.getLostReportId() != null) {
                ItemReport lost = ReportDatabase.loadReport(claim.getLostReportId());

                if (lost != null && lost.getStatus() == ReportStatus.OPEN) {
                    error = ReportService.changeStatus(lost, ReportStatus.RESOLVED);
                    if (error != null)
                        return error;
                }
            }
        }

        // Notify claimant about new claim status
        NotificationService.sendNotification(claim.getClaimantId(), NotificationType.CLAIM, "Your claim for " + claim.getFoundReportTitle() + " is now " + newStatus.toString() + ".", claim.getFoundReportId(), claim.getId());

        return null;
    }


    // Retrieve claim history with authorization
    public static ArrayList<ClaimHistory> loadHistory(int claimId) throws SQLException {
        Claim claim = ClaimDatabase.loadClaim(claimId);

        if (!canViewClaim(Session.getUser(), claim))
            throw new SecurityException("You cannot view this claim history.");

        return ClaimDatabase.loadHistory(claimId);
    }
}
