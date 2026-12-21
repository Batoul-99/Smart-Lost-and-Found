package org.example;

import javafx.beans.property.SimpleStringProperty;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Optional;

public class ClaimListView extends Stage {
    private boolean admin;

    private TableView<Claim> table = new TableView<>();

    private Label ldetails = new Label("Select a claim to view its details.");

    private Button btnRefresh = new Button("Refresh");
    private Button btnHistory = new Button("View History");
    private Button btnReview = new Button("Start Review");
    private Button btnApprove = new Button("Approve");
    private Button btnReject = new Button("Reject");
    private Button btnReturned = new Button("Mark as Returned");
    private Button btnClose = new Button("Close");


    public ClaimListView() {
        User user = Session.getUser();
        if (user == null)
            throw new SecurityException("Please log in first.");

        admin = user.isAdmin();

        initOwner(Main.getStage());
        initModality(Modality.APPLICATION_MODAL);
        if (admin)
            setTitle("Manage Claims");
        else
            setTitle("My Claims");

        VBox vb = new VBox(15);
        vb.setPadding(new Insets(20));

        Label ltitle = new Label(admin ? "Manage Claims" : "My Claims");
        ltitle.setStyle("-fx-font-size: 22px; -fx-font-weight: bold;");

        createTable();
        table.setPrefHeight(280);
        ldetails.setWrapText(true);

        ScrollPane sp = new ScrollPane(ldetails);
        sp.setFitToWidth(true);
        sp.setPrefHeight(200);

        HBox hb1 = new HBox(10);
        hb1.setAlignment(Pos.CENTER_LEFT);
        hb1.getChildren().addAll(btnRefresh, btnHistory);

        HBox hb2 = new HBox(10);
        hb2.setAlignment(Pos.CENTER_LEFT);

        // Only administrators can review claims
        if (admin) {
            hb2.getChildren().addAll(btnReview, btnApprove,btnReject, btnReturned);
        }
        hb2.getChildren().add(btnClose);


        btnRefresh.setOnAction(e -> {
            loadClaims();
        });

        btnHistory.setOnAction(e -> {
            showHistory();
        });

        btnReview.setOnAction(e -> {
            changeStatus(ClaimStatus.UNDER_REVIEW);
        });

        btnApprove.setOnAction(e -> {
            changeStatus(ClaimStatus.APPROVED);
        });

        btnReject.setOnAction(e -> {
            changeStatus(ClaimStatus.REJECTED);
        });

        btnReturned.setOnAction(e -> {
            changeStatus(ClaimStatus.RETURNED);
        });

        btnClose.setOnAction(e -> {
            close();
        });


        // When the user selects a claim
        table.getSelectionModel().selectedItemProperty().addListener((obs, oldClaim, newClaim) -> {
                    showDetails(newClaim);
                    updateButtons(newClaim);
                });


        vb.getChildren().addAll(
                ltitle, hb1, table,
                new Label("Claim Details:"),
                sp, hb2);

        setScene(new Scene(vb, 850, 650));
        loadClaims();
    }


    // Creating table function here
    private void createTable() {
        TableColumn<Claim, String> colId = new TableColumn<>("Claim ID");

        colId.setCellValueFactory(data ->
                new SimpleStringProperty(String.valueOf(data.getValue().getId())));


        TableColumn<Claim, String> colTitle = new TableColumn<>("Found Item");

        colTitle.setCellValueFactory(data ->
                new SimpleStringProperty(data.getValue().getFoundReportTitle()));


        TableColumn<Claim, String> colClaimant = new TableColumn<>("Claimant");

        colClaimant.setCellValueFactory(data ->
                new SimpleStringProperty(data.getValue().getClaimantName()));


        TableColumn<Claim, String> colStatus = new TableColumn<>("Status");

        colStatus.setCellValueFactory(data ->
                new SimpleStringProperty(data.getValue().getStatus().toString()));


        TableColumn<Claim, String> colDate = new TableColumn<>("Submitted At");

        colDate.setCellValueFactory(data ->
                new SimpleStringProperty(String.valueOf(data.getValue().getCreatedAt())));


        colId.setPrefWidth(80);
        colTitle.setPrefWidth(200);
        colClaimant.setPrefWidth(150);
        colStatus.setPrefWidth(120);
        colDate.setPrefWidth(220);

        table.getColumns().addAll(colId, colTitle, colClaimant,colStatus, colDate);
    }


    // Loading claims depending on user role
    private void loadClaims() {
        try {
            ArrayList<Claim> claims;

            if (admin)
                claims = ClaimService.loadAllClaims();
            else
                claims = ClaimService.loadMyClaims();

            table.getSelectionModel().clearSelection();

            table.getItems().clear();
            table.getItems().addAll(claims);

            showDetails(null);
            updateButtons(null);

        } catch (SQLException e) {
            Dialogs.dbError(e);

        } catch (SecurityException e) {
            Dialogs.error(e.getMessage());
        }
    }


    // Display selected claim details
    private void showDetails(Claim claim) {
        if (claim == null) {
            ldetails.setText("Select a claim to view its details.");
            return;
        }

        if (!ClaimService.canViewClaim(Session.getUser(), claim)) {
            ldetails.setText("You cannot view this claim.");
            return;
        }

        String details =
                "Claim ID: " + claim.getId() + "\nFound Item: " + claim.getFoundReportTitle() + "\nClaimant: " + claim.getClaimantName() + "\nStatus: " + claim.getStatus() + "\n\nOwnership Explanation:\n" + claim.getOwnershipExplanation() + "\n\nPrivate Identifying Details:\n" + claim.getIdentifyingDetails();
        if (claim.getReviewerId() != null) {
            details += "\n\nReviewer ID: " + claim.getReviewerId();
        }

        if (claim.getDecisionReason() != null) {
            details += "\nDecision Reason: " + claim.getDecisionReason();
        }

        if (claim.getDecisionDate() != null) {
            details += "\nDecision Date: " + claim.getDecisionDate();
        }

        ldetails.setText(details);
    }


    // HONEEE Enable or disable buttons depending on claim status
    private void updateButtons(Claim claim) {
        btnHistory.setDisable(claim == null);
        btnReview.setDisable(true);
        btnApprove.setDisable(true);
        btnReject.setDisable(true);
        btnReturned.setDisable(true);

        if (claim == null || !admin)
            return;

        ClaimStatus status = claim.getStatus();

        if (status == ClaimStatus.PENDING) {
            btnReview.setDisable(false);
        }

        else if (status == ClaimStatus.UNDER_REVIEW) {
            btnApprove.setDisable(false);
            btnReject.setDisable(false);
        }

        else if (status == ClaimStatus.APPROVED) {
            btnReturned.setDisable(false);
        }
    }


    // Changing the selected claim status
    private void changeStatus(ClaimStatus newStatus) {

        Claim selected = table.getSelectionModel().getSelectedItem();

        if (selected == null)
            return;

        String reason = null;

        if (newStatus == ClaimStatus.APPROVED ||newStatus == ClaimStatus.REJECTED) {

            TextInputDialog dialog = new TextInputDialog();

            dialog.initOwner(this);
            dialog.setTitle("Claim Decision");
            dialog.setHeaderText("Change status to " + newStatus);
            dialog.setContentText("Decision reason:");

            Optional<String> result = dialog.showAndWait();

            if (result.isEmpty())
                return;

            reason = result.get();
        }

        else if (newStatus == ClaimStatus.UNDER_REVIEW) {
            reason = "Claim review started.";
        }

        else if (newStatus == ClaimStatus.RETURNED) {
            Alert alert = new Alert(Alert.AlertType.CONFIRMATION);

            alert.initOwner(this);
            alert.setTitle("Confirm Return");
            alert.setHeaderText("Has the item been physically returned?");
            alert.setContentText("This will resolve the associated reports.");

            Optional<ButtonType> result = alert.showAndWait();

            if (result.isEmpty() || result.get() != ButtonType.OK)
                return;

            reason = "Item returned to its owner.";
        }

        try {
            String error = ClaimService.reviewClaim(selected.getId(), newStatus, reason);

            if (error == null) {
                Dialogs.info("Claim status updated successfully!");
                loadClaims();
            }

            else {
                Dialogs.error(error);
                loadClaims();
            }

        } catch (SQLException e) {
            Dialogs.dbError(e);

        } catch (SecurityException e) {
            Dialogs.error(e.getMessage());
        }
    }


    // Display claim history
    private void showHistory() {
        Claim selected = table.getSelectionModel().getSelectedItem();

        if (selected == null)
            return;

        try {
            ArrayList<ClaimHistory> history = ClaimService.loadHistory(selected.getId());

            Stage stage = new Stage();
            stage.initOwner(this);
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.setTitle("Claim History");

            VBox vb = new VBox(15);
            vb.setPadding(new Insets(20));

            Label ltitle = new Label("History of Claim #" + selected.getId());
            ltitle.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");

            ListView<String> lv = new ListView<>();
            for (ClaimHistory h : history) {
                String oldStatus;

                if (h.getOldStatus() == null)
                    oldStatus = "New Claim";
                else
                    oldStatus = h.getOldStatus().toString();

                String record = oldStatus + " -> " + h.getNewStatus() +"\nChanged by User #" + h.getChangedBy() +"\nReason: " + h.getReason() +"\nDate: " + h.getChangedAt();
                lv.getItems().add(record);
            }

            Button btnCloseHistory = new Button("Close");
            btnCloseHistory.setOnAction(e -> {
                stage.close();
            });

            vb.getChildren().addAll(ltitle, lv, btnCloseHistory);

            stage.setScene(new Scene(vb, 550, 400));
            stage.showAndWait();

        } catch (SQLException e) {
            Dialogs.dbError(e);

        } catch (SecurityException e) {
            Dialogs.error(e.getMessage());
        }
    }
}
