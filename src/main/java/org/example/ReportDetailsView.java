package org.example;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;

import java.sql.SQLException;
import java.util.List;

public class ReportDetailsView extends Stage {

    private int reportId;
    private ReportListView listView;   // the list behind this window (to refresh it after a change)
    private VBox root = new VBox(15);

    public ReportDetailsView(int reportId, ReportListView listView) {
        this.reportId = reportId;
        this.listView = listView;
        initOwner(Main.getStage());
        setTitle("Report #" + reportId);
        root.setPadding(new Insets(20));
        setScene(new Scene(new ScrollPane(root), 760, 640));
        loadReport();
    }

    // (re)builds the whole window from the database
    private void loadReport() {
        root.getChildren().clear();

        ItemReport report;
        List<HistoryEntry> history;
        try {
            report = ReportService.getById(reportId);
            history = ReportService.getHistory(reportId);
        } catch (SQLException e) {
            root.getChildren().add(new Label("Database error: " + e.getMessage()));
            return;
        }
        if (report == null) {
            root.getChildren().add(new Label("This report does not exist anymore."));
            return;
        }
        User user = Session.getUser();

        // title + status badge
        Label lblTitle = new Label(report.getType() + " item: " + report.getTitle());
        lblTitle.setFont(Font.font("Arial", FontWeight.BOLD, 20));
        Label lblStatus = new Label(report.getStatus().toString());
        lblStatus.setStyle("-fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 3 10 3 10; "
                + "-fx-background-radius: 10; -fx-background-color: " + StatusColors.of(report.getStatus()) + ";");
        HBox header = new HBox(12);
        header.getChildren().addAll(lblTitle, lblStatus);
        header.setAlignment(Pos.CENTER_LEFT);

        // all the information
        GridPane info = new GridPane();
        info.setHgap(12);
        info.setVgap(6);
        int row = 0;
        row = addLine(info, row, "Category", report.getCategoryName());
        row = addLine(info, row, "Description", report.getDescription());
        row = addLine(info, row, "Color", report.getColor());
        row = addLine(info, row, "Brand", report.getBrand());
        row = addLine(info, row, "Distinguishing features", report.getFeatures());
        row = addLine(info, row, report.getDateLabel(), String.valueOf(report.getItemDate()));
        row = addLine(info, row, "Location", report.getLocation());
        if (report instanceof FoundReport) {
            FoundReport found = (FoundReport) report;
            row = addLine(info, row, "Currently held at", found.getHeldAt());
        }
        row = addLine(info, row, "Reported by", report.getOwnerName());

        // private details: full value only for the owner and the admin
        if (report.getPrivateDetails() != null) {
            String value;
            if (Permissions.canSeePrivateDetails(user, report)) {
                value = report.getPrivateDetails() + "   (only you and the admin can see this)";
            } else {
                value = report.getMaskedPrivateDetails() + "   (hidden)";
            }
            row = addLine(info, row, "Private details", value);
        }
        row = addLine(info, row, "Created", Dialogs.format(report.getCreatedAt()));
        addLine(info, row, "Last update", Dialogs.format(report.getUpdatedAt()));

        // photo
        VBox photoBox = new VBox(5);
        String url = ImageStore.toUrl(report.getPhotoPath());
        if (url != null) {
            ImageView photo = new ImageView(new Image(url, 220, 180, true, true, true));
            photoBox.getChildren().add(photo);
        } else if (report.getPhotoPath() == null) {
            photoBox.getChildren().add(new Label("No photo"));
        } else {
            photoBox.getChildren().add(new Label("Photo file not found"));
        }

        HBox body = new HBox(25);
        body.getChildren().addAll(info, photoBox);
        root.getChildren().addAll(header, body, createButtons(report, user), createHistoryTable(history));
    }

    // only the buttons that this user is allowed to use
    private HBox createButtons(ItemReport report, User user) {
        HBox buttons = new HBox(10);
        buttons.setAlignment(Pos.CENTER_LEFT);

        if (Permissions.canEdit(user, report)) {
            Button btEdit = new Button("Edit");
            btEdit.setOnAction(e -> {
                ReportFormView form = new ReportFormView(report);
                form.showAndWait();   // waits until the form is closed
                reportChanged();
            });
            buttons.getChildren().add(btEdit);
        }

        if (Permissions.canDelete(user, report)) {
            Button btDelete = new Button("Delete");
            btDelete.setStyle("-fx-text-fill: #b22222;");
            btDelete.setOnAction(e -> deleteReport(report));
            buttons.getChildren().add(btDelete);
        }

        List<ReportStatus> statuses = Permissions.allowedStatuses(user, report);
        if (!statuses.isEmpty()) {
            ComboBox<ReportStatus> cbStatus = new ComboBox<>();
            cbStatus.getItems().addAll(statuses);
            cbStatus.setPromptText("Mark as...");
            Button btApply = new Button("Apply status");
            btApply.setOnAction(e -> changeStatus(report, cbStatus.getValue()));
            buttons.getChildren().addAll(new Label("   Status:"), cbStatus, btApply);
        }

        // Find matches for an open lost report
        if (MatchingService.canManageMatches(user, report)) {
            Button btMatches = new Button("Find Matches");

            btMatches.setOnAction(e -> {
                MatchView view = new MatchView(report, listView);
                view.showAndWait();
            });
            buttons.getChildren().add(btMatches);
        }

        // Added hon to  Submit claim directly from a found report
        if (user != null && report.getType() == ReportType.FOUND && report.getStatus() == ReportStatus.OPEN && !Permissions.isOwner(user, report)) {
            Button btClaim = new Button("Submit Claim");

            btClaim.setOnAction(e -> {
                ClaimFormView form = new ClaimFormView(report.getId(), null);
                form.showAndWait();

                if (form.isSubmitted()) {
                    if (listView != null)
                        listView.refresh();
                    close();
                }
            });
            buttons.getChildren().add(btClaim);
        }

        if (buttons.getChildren().isEmpty()) {
            buttons.getChildren().add(new Label("Only the owner or an administrator can change this report."));
        }
        return buttons;
    }

    private VBox createHistoryTable(List<HistoryEntry> history) {
        Label lblHistory = new Label("History");
        lblHistory.setFont(Font.font("Arial", FontWeight.BOLD, 15));

        TableView<HistoryEntry> table = new TableView<>();

        TableColumn<HistoryEntry, String> whenColumn = new TableColumn<>("When");
        whenColumn.setCellValueFactory(new PropertyValueFactory<>("changedAtText"));
        whenColumn.setPrefWidth(120);

        TableColumn<HistoryEntry, String> byColumn = new TableColumn<>("By");
        byColumn.setCellValueFactory(new PropertyValueFactory<>("changedByName"));
        byColumn.setPrefWidth(120);

        TableColumn<HistoryEntry, String> actionColumn = new TableColumn<>("Action");
        actionColumn.setCellValueFactory(new PropertyValueFactory<>("action"));
        actionColumn.setPrefWidth(110);

        TableColumn<HistoryEntry, String> fieldColumn = new TableColumn<>("Field");
        fieldColumn.setCellValueFactory(new PropertyValueFactory<>("field"));
        fieldColumn.setPrefWidth(120);

        TableColumn<HistoryEntry, String> oldColumn = new TableColumn<>("Old value");
        oldColumn.setCellValueFactory(new PropertyValueFactory<>("oldValue"));
        oldColumn.setPrefWidth(120);

        TableColumn<HistoryEntry, String> newColumn = new TableColumn<>("New value");
        newColumn.setCellValueFactory(new PropertyValueFactory<>("newValue"));
        newColumn.setPrefWidth(120);

        table.getColumns().addAll(whenColumn, byColumn, actionColumn, fieldColumn, oldColumn, newColumn);
        table.getItems().addAll(history);
        table.setPrefHeight(200);
        table.setPlaceholder(new Label("No history"));

        VBox box = new VBox(8);
        box.getChildren().addAll(lblHistory, table);
        return box;
    }

    private void changeStatus(ItemReport report, ReportStatus status) {
        if (status == null) {
            Dialogs.info("Choose a status first");
            return;
        }
        if (!Dialogs.confirm("Mark this report as " + status + "?")) {
            return;
        }
        try {
            String error = ReportService.changeStatus(report, status);
            if (error != null) {
                Dialogs.error(error);
                return;
            }
            reportChanged();
        } catch (SQLException e) {
            Dialogs.dbError(e);
        }
    }

    private void deleteReport(ItemReport report) {
        if (!Dialogs.confirm("Delete the report \"" + report.getTitle() + "\"? You can't undo this.")) {
            return;
        }
        try {
            String error = ReportService.delete(report);
            if (error != null) {
                Dialogs.error(error);
                return;
            }
            listView.refresh();
            close();
        } catch (SQLException e) {
            Dialogs.dbError(e);
        }
    }

    // reload this window and the list behind it
    private void reportChanged() {
        loadReport();
        listView.refresh();
    }

    // adds "label: value" in the grid and returns the next row number
    private int addLine(GridPane grid, int row, String label, String value) {
        Label lblName = new Label(label + ":");
        lblName.setStyle("-fx-font-weight: bold;");
        if (value == null || value.trim().isEmpty()) {
            value = "-";
        }
        Label lblValue = new Label(value);
        lblValue.setWrapText(true);
        lblValue.setMaxWidth(320);
        grid.add(lblName, 0, row);
        grid.add(lblValue, 1, row);
        return row + 1;
    }
}