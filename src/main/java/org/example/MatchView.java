package org.example;

import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.sql.SQLException;
import java.util.ArrayList;
import javafx.application.Platform;

public class MatchView extends Stage {

    private ItemReport lost;
    private ReportListView listView;

    private TableView<MatchResult> table = new TableView<>();

    private Label lmessage = new Label();
    private Label ldetails = new Label();

    private Button btnFind = new Button("Find Matches");
    private Button btnDetails = new Button("View Details");
    private Button btnDismiss = new Button("Not a Match");
    private Button btnClaim = new Button("Submit Claim");

    private ProgressIndicator progress = new ProgressIndicator();

    public MatchView(ItemReport lost, ReportListView listView) {
        this.lost = lost;
        this.listView = listView;

        initOwner(Main.getStage());
        setTitle("Potential Matches");

        VBox vb = new VBox(15);
        vb.setPadding(new Insets(20));

        Label ltitle = new Label("Lost item: " + lost.getTitle());
        ltitle.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");

        //Animation Progress
        progress.setPrefSize(35, 35);
        progress.setVisible(false);
        progress.setManaged(false);

        HBox hb = new HBox(10);
        hb.getChildren().addAll(btnFind, progress, lmessage);

        // Creating the table
        createTable();
        ldetails.setWrapText(true);

        // Disable buttons until the user selects a match
        btnDetails.setDisable(true);
        btnDismiss.setDisable(true);
        btnClaim.setDisable(true);

        HBox hbButtons = new HBox(10);
        hbButtons.getChildren().addAll(btnDetails, btnDismiss, btnClaim);

        btnFind.setOnAction(e -> {
            searchMatches();
        });
        btnDetails.setOnAction(e -> {
            viewDetails();
        });
        btnDismiss.setOnAction(e -> {
            try {
                dismissMatch();
            } catch (SQLException ex) {
                throw new RuntimeException(ex);
            }
        });

        btnClaim.setOnAction(e -> {
            submitClaim();
        });

        table.getSelectionModel().selectedItemProperty().addListener((obs, oldMatch, newMatch) -> {

            if (newMatch == null) {

                ldetails.setText("");

                btnDetails.setDisable(true);
                btnDismiss.setDisable(true);
                btnClaim.setDisable(true);
            }
            else {

                ldetails.setText(newMatch.getScoreDetails());

                btnDetails.setDisable(false);
                btnDismiss.setDisable(false);
                btnClaim.setDisable(false);
            }
        });

        vb.getChildren().addAll(ltitle, hb, table,new Label("Score Explanation:"), ldetails, hbButtons);
        setScene(new Scene(vb, 760, 500));

        // Automatically search lamma l window opens
        setOnShown(e -> {
            searchMatches();
        });
    }


    // Creating TableView
    private void createTable() {

        TableColumn<MatchResult, Integer> idColumn = new TableColumn<>("Match ID");
        idColumn.setCellValueFactory(new PropertyValueFactory<>("id"));

        TableColumn<MatchResult, String> foundColumn = new TableColumn<>("Found Item");
        foundColumn.setCellValueFactory(new PropertyValueFactory<>("foundReportTitle"));

        TableColumn<MatchResult, Double> scoreColumn = new TableColumn<>("Match Score (%)");
        scoreColumn.setCellValueFactory(new PropertyValueFactory<>("score"));

        TableColumn<MatchResult, MatchStatus> statusColumn = new TableColumn<>("Status");
        statusColumn.setCellValueFactory(new PropertyValueFactory<>("status"));

        idColumn.setPrefWidth(100);
        foundColumn.setPrefWidth(250);
        scoreColumn.setPrefWidth(180);
        statusColumn.setPrefWidth(150);

        table.getColumns().addAll(idColumn, foundColumn, scoreColumn, statusColumn);
        table.setPlaceholder(new Label("No potential matches"));
        table.setPrefHeight(280);
    }


    private void searchMatches() {
        if (!MatchingService.canManageMatches(Session.getUser(), lost)) {
            Dialogs.error("You cannot manage these matches.");
            return;
        }

        btnFind.setDisable(true);
        table.getSelectionModel().clearSelection();
        table.setDisable(true);

        // Start animation
        progress.setVisible(true);
        progress.setManaged(true);
        lmessage.setText("Searching for matches...");

        // Creating Runnable (threading partttt)
        Runnable job = new Runnable() {
            @Override
            public void run() {
                try {
                    // Background operations
                    ArrayList<MatchResult> matches =MatchingService.refreshMatches(lost);

                    // Updating JavaFX interface
                    Platform.runLater(() -> {
                        table.getItems().setAll(matches);
                        lmessage.setText(matches.size() + " potential matches found");
                        finishSearch();
                    });
                } catch (Exception e) {
                    Platform.runLater(() -> {
                        lmessage.setText("Search failed");
                        finishSearch();
                        Dialogs.error(e.getMessage());
                    });
                }
            }
        };

        //create and start l thread
        Thread t1 = new Thread(job);
        t1.setDaemon(true);
        t1.start();
    }


    // Stop animation and enable the interface again
    private void finishSearch() {

        progress.setVisible(false);
        progress.setManaged(false);

        btnFind.setDisable(false);
        table.setDisable(false);
    }


    // Open the selected found report
    private void viewDetails() {
        MatchResult selected = table.getSelectionModel().getSelectedItem();
        if (selected == null)
            return;
        ReportDetailsView details = new ReportDetailsView(selected.getFoundReportId(), listView);
        details.showAndWait();
    }


    // Mark the selected match as NOT_A_MATCH
    private void dismissMatch() throws SQLException {
        MatchResult selected = table.getSelectionModel().getSelectedItem();
        if (selected == null)
            return;
        if (!Dialogs.confirm("Mark this candidate as not a match?"))
            return;

        try {
            boolean success = MatchingService.dismissMatch(selected.getId());
            if (success) {
                table.getItems().remove(selected);
                lmessage.setText(table.getItems().size() + " potential matches found");
                Dialogs.info("Match dismissed successfully.");
            }
            else {
                Dialogs.error("Unable to dismiss this match.");
            }
        } catch (SQLException e) {
            Dialogs.dbError(e);
        }
    }


    private void submitClaim() {
        MatchResult selected = table.getSelectionModel().getSelectedItem();
        if (selected == null)
            return;

        ClaimFormView form = new ClaimFormView(selected.getFoundReportId(), selected.getLostReportId());
        form.showAndWait();

        if (form.isSubmitted()) {
            // Refresh the displayed matches
            searchMatches();
        }
    }


}