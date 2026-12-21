package org.example;

import com.google.gson.JsonParseException;
import javafx.animation.Animation;
import javafx.animation.FadeTransition;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.control.TextArea;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.FileChooser;
import javafx.util.Duration;

import java.io.File;
import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;

// screen to export reports to a JSON file and import reports from a JSON file
// the work is done in a background thread with a progress bar and a Cancel button
public class JsonView extends VBox {

    private Button btExport = new Button("Export reports to JSON...");
    private Button btImport = new Button("Import reports from JSON...");
    private Button btCancel = new Button("Cancel");
    private ProgressBar progressBar = new ProgressBar(0);
    private Label lblStatus = new Label("Ready");
    private TextArea taLog = new TextArea();
    private FadeTransition blink;

    private boolean cancelled;   // set by the Cancel button, read by the background thread

    public JsonView() {
        setSpacing(12);
        setPadding(new Insets(15));

        Label lblTitle = new Label("Import / Export JSON");
        lblTitle.setFont(Font.font("Arial", FontWeight.BOLD, 18));

        String what;
        if (Session.getUser().isAdmin()) {
            what = "Export: all the reports.";
        } else {
            what = "Export: your own reports.";
        }
        Label lblInfo = new Label(what + " Passwords, private details and claim evidence are never exported.\n"
                + "Import: every record is checked (missing fields, wrong values, duplicates) before it is saved.");
        lblInfo.setStyle("-fx-text-fill: #555;");

        btExport.setOnAction(e -> exportReports());
        btImport.setOnAction(e -> importReports());
        btCancel.setDisable(true);
        btCancel.setOnAction(e -> {
            setCancelled(true);
            lblStatus.setText("Cancelling...");
        });
        HBox buttons = new HBox(10);
        buttons.getChildren().addAll(btExport, btImport, btCancel);

        progressBar.setPrefWidth(300);
        HBox progressRow = new HBox(10);
        progressRow.getChildren().addAll(progressBar, lblStatus);
        progressRow.setAlignment(Pos.CENTER_LEFT);

        blink = new FadeTransition(Duration.millis(500), lblStatus);
        blink.setFromValue(1.0);
        blink.setToValue(0.3);
        blink.setCycleCount(Animation.INDEFINITE);
        blink.setAutoReverse(true);

        taLog.setEditable(false);
        taLog.setPromptText("Results will appear here");
        VBox.setVgrow(taLog, Priority.ALWAYS);

        getChildren().addAll(lblTitle, lblInfo, buttons, progressRow, new Label("Results:"), taLog);
    }

    // synchronized: the JavaFX thread writes this value and the background thread reads it
    private synchronized void setCancelled(boolean value) {
        cancelled = value;
    }

    private synchronized boolean isCancelled() {
        return cancelled;
    }

    // ======================= EXPORT =======================

    private void exportReports() {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Save reports as JSON");
        chooser.setInitialFileName("reports-export.json");
        chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("JSON files", "*.json"));
        File file = chooser.showSaveDialog(Main.getStage());
        if (file == null) {
            return;
        }

        start("Exporting...");
        Runnable job = new Runnable() {
            @Override
            public void run() {
                try {
                    List<ItemReport> reports;
                    if (Session.getUser().isAdmin()) {
                        reports = ReportDatabase.loadReports();
                    } else {
                        reports = ReportService.myReports(new SearchCriteria());
                    }
                    ArrayList<Claim> claims = ClaimDatabase.loadAllClaims();

                    ArrayList<ReportJson> list = new ArrayList<>();
                    for (int i = 0; i < reports.size(); i++) {
                        if (isCancelled()) {
                            Platform.runLater(() -> {
                                log("Export cancelled, no file was written.");
                                finish("Export cancelled");
                            });
                            return;
                        }
                        list.add(JsonService.toJson(reports.get(i), claims));

                        double progress = (i + 1.0) / reports.size();
                        Platform.runLater(() -> progressBar.setProgress(progress));
                    }

                    JsonService.writeFile(file, JsonService.createExport(list));

                    int count = list.size();
                    Platform.runLater(() -> {
                        progressBar.setProgress(1);
                        log(count + " report(s) exported to " + file.getAbsolutePath());
                        finish("Export finished");
                    });
                } catch (SQLException | IOException e) {
                    Platform.runLater(() -> {
                        log("Export failed: " + e.getMessage());
                        finish("Export failed");
                    });
                }
            }
        };

        Thread thread = new Thread(job);
        thread.setDaemon(true);
        thread.start();
    }

    // ======================= IMPORT =======================

    private void importReports() {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Choose a JSON file");
        chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("JSON files", "*.json"));
        File file = chooser.showOpenDialog(Main.getStage());
        if (file == null) {
            return;
        }

        start("Importing " + file.getName() + "...");
        Runnable job = new Runnable() {
            @Override
            public void run() {
                try {
                    // 1. read and parse the file
                    ReportExport data;
                    try {
                        data = JsonService.readFile(file);
                    } catch (JsonParseException e) {
                        Platform.runLater(() -> {
                            log("Import refused: the file is not valid JSON (" + shortMessage(e) + ")");
                            finish("Import failed");
                        });
                        return;
                    }

                    // 2. check version and structure
                    String error = JsonService.checkFile(data);
                    if (error != null) {
                        Platform.runLater(() -> {
                            log("Import refused: " + error);
                            finish("Import failed");
                        });
                        return;
                    }

                    // 3. check and save every record
                    List<Category> categories = CategoryDatabase.loadCategories();
                    ArrayList<ItemReport> existing = new ArrayList<>(ReportDatabase.loadReports());
                    HashSet<Integer> seenIds = new HashSet<>();
                    ArrayList<ReportJson> records = data.getReports();

                    int imported = 0;
                    int skipped = 0;
                    boolean stopped = false;
                    for (int i = 0; i < records.size(); i++) {
                        if (isCancelled()) {
                            stopped = true;
                            break;
                        }
                        String reason = JsonService.importRecord(records.get(i), categories, existing, seenIds);
                        int number = i + 1;
                        if (reason == null) {
                            imported++;
                        } else {
                            skipped++;
                            Platform.runLater(() -> log("Record " + number + " skipped: " + reason));
                        }
                        double progress = (i + 1.0) / records.size();
                        Platform.runLater(() -> progressBar.setProgress(progress));
                    }

                    // 4. summary
                    int importedCount = imported;
                    int skippedCount = skipped;
                    boolean wasStopped = stopped;
                    Platform.runLater(() -> {
                        log(importedCount + " report(s) imported, " + skippedCount + " skipped.");
                        if (wasStopped) {
                            log("Import cancelled by the user (the reports before that point are saved).");
                            finish("Import cancelled");
                        } else {
                            finish("Import finished");
                        }
                    });
                } catch (SQLException | IOException e) {
                    Platform.runLater(() -> {
                        log("Import failed: " + e.getMessage());
                        finish("Import failed");
                    });
                }
            }
        };

        Thread thread = new Thread(job);
        thread.setDaemon(true);
        thread.start();
    }

    // ======================= helpers =======================

    private void start(String message) {
        setCancelled(false);
        btExport.setDisable(true);
        btImport.setDisable(true);
        btCancel.setDisable(false);
        progressBar.setProgress(0);
        lblStatus.setText(message);
        blink.play();
        log("---- " + message);
    }

    private void finish(String message) {
        blink.stop();
        lblStatus.setOpacity(1);
        lblStatus.setText(message);
        btExport.setDisable(false);
        btImport.setDisable(false);
        btCancel.setDisable(true);
    }

    private void log(String line) {
        taLog.appendText(line + "\n");
    }

    // Gson messages are long, we keep only the first line
    private String shortMessage(Exception e) {
        String message = e.getMessage();
        if (message == null) {
            return "unknown error";
        }
        int end = message.indexOf("\n");
        if (end > 0) {
            message = message.substring(0, end);
        }
        // remove the Java class name at the start, ex: "java.lang.IllegalStateException: "
        if (message.startsWith("java") || message.startsWith("com.")) {
            int colon = message.indexOf(": ");
            if (colon > 0) {
                message = message.substring(colon + 2);
            }
        }
        return message;
    }
}
