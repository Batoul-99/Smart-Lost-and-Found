package org.example;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.sql.SQLException;

public class ClaimFormView extends Stage {

    private int foundReportId;
    private Integer lostReportId;

    private boolean submitted = false;

    private TextArea taExplanation = new TextArea();
    private TextArea taDetails = new TextArea();

    private Button btnSubmit = new Button("Submit Claim");
    private Button btnCancel = new Button("Cancel");

    public ClaimFormView(int foundReportId, Integer lostReportId) {

        this.foundReportId = foundReportId;
        this.lostReportId = lostReportId;

        initOwner(Main.getStage());
        initModality(Modality.APPLICATION_MODAL);

        setTitle("Submit Ownership Claim");

        VBox vb = new VBox(15);
        vb.setPadding(new Insets(20));

        Label ltitle = new Label("Submit Ownership Claim");
        ltitle.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");

        Label lfound = new Label();

        // Retrieve the found report title
        try {

            ItemReport found = ReportDatabase.loadReport(foundReportId);

            if (found != null)
                lfound.setText("Found Item: " + found.getTitle());
            else {
                lfound.setText("Report not found.");
                btnSubmit.setDisable(true);
            }

        } catch (SQLException e) {

            Dialogs.dbError(e);
            btnSubmit.setDisable(true);
        }

        Label lexplanation = new Label("Ownership Explanation *");

        taExplanation.setPromptText("Explain why this item belongs to you...");
        taExplanation.setWrapText(true);
        taExplanation.setPrefRowCount(4);

        Label ldetails = new Label("Private Identifying Details");

        taDetails.setPromptText("Enter distinguishing features or private evidence...");
        taDetails.setWrapText(true);
        taDetails.setPrefRowCount(4);

        Label lprivacy = new Label("Only you and administrators can view this information.");
        lprivacy.setWrapText(true);

        HBox hb = new HBox(10);
        hb.setAlignment(Pos.CENTER_RIGHT);
        hb.getChildren().addAll(btnCancel, btnSubmit);

        btnSubmit.setOnAction(e -> {
            submitClaim();
        });

        btnCancel.setOnAction(e -> {
            close();
        });

        vb.getChildren().addAll(ltitle, lfound,lexplanation, taExplanation,ldetails, taDetails,lprivacy, hb);
        setScene(new Scene(vb, 550, 480));
    }


    // Submit the claim using ClaimService
    private void submitClaim() {
        String explanation = taExplanation.getText();
        String details = taDetails.getText();

        try {
            String error = ClaimService.submitClaim(foundReportId, lostReportId, explanation, details);
            if (error == null) {
                submitted = true;
                Dialogs.info("Claim submitted successfully!");
                close();
            }
            else {
                Dialogs.error(error);
            }
        } catch (SQLException e) {
            Dialogs.dbError(e);
        }
    }


    public boolean isSubmitted() {
        return submitted;
    }
}
