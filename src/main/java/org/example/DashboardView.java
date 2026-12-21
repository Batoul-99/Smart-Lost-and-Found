package org.example;

import javafx.animation.Animation;
import javafx.animation.FadeTransition;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.application.Platform;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.CategoryAxis;
import javafx.scene.chart.LineChart;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.PieChart;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.util.Duration;

import java.sql.SQLException;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.TreeMap;

public class DashboardView extends ScrollPane {

    // filters (only for the admin)
    private ComboBox<Category> cbCategory = new ComboBox<>();
    private ComboBox<ReportStatus> cbStatus = new ComboBox<>();
    private DatePicker dpFrom = new DatePicker();
    private DatePicker dpTo = new DatePicker();

    private Button btRefresh = new Button("Refresh");
    private ProgressBar progressBar = new ProgressBar(0);
    private Label lblStatus = new Label();
    private FadeTransition blink;

    // the 4 numbers at the top
    private Label lblLost = new Label("0");
    private Label lblFound = new Label("0");
    private Label lblOpenClaims = new Label("0");
    private Label lblReturned = new Label("0");

    // charts
    private BarChart<String, Number> categoryChart = new BarChart<>(new CategoryAxis(), new NumberAxis());
    private LineChart<String, Number> timeChart = new LineChart<>(new CategoryAxis(), new NumberAxis());
    private PieChart claimChart = new PieChart();
    private ReturnRateGauge gauge = new ReturnRateGauge(320, 260);

    private Timeline counting;   // the animation that counts the numbers up
    private int step;            // used by the counting animation

    public DashboardView() {
        User user = Session.getUser();

        VBox content = new VBox(15);
        content.setPadding(new Insets(15));

        Label lblTitle = new Label("Dashboard");
        lblTitle.setFont(Font.font("Arial", FontWeight.BOLD, 18));
        content.getChildren().add(lblTitle);

        if (user.isAdmin()) {
            content.getChildren().add(createFilterBar());
        }

        // refresh button + progress bar + status text
        progressBar.setPrefWidth(200);
        btRefresh.setOnAction(e -> loadStatistics());
        HBox progressRow = new HBox(10);
        progressRow.getChildren().addAll(btRefresh, progressBar, lblStatus);
        progressRow.setAlignment(Pos.CENTER_LEFT);
        content.getChildren().add(progressRow);

        // "Calculating..." blinks while the thread is working
        blink = new FadeTransition(Duration.millis(500), lblStatus);
        blink.setFromValue(1.0);
        blink.setToValue(0.3);
        blink.setCycleCount(Animation.INDEFINITE);
        blink.setAutoReverse(true);

        // the 4 cards
        HBox cards = new HBox(15);
        cards.getChildren().addAll(
                createCard(lblLost, "Lost reports", "#d9534f"),
                createCard(lblFound, "Found reports", "#1f77b4"),
                createCard(lblOpenClaims, "Open claims", "#f0ad4e"),
                createCard(lblReturned, "Returned items", "#2ca02c"));
        content.getChildren().add(cards);

        // the charts
        categoryChart.setTitle("Reports per category");
        categoryChart.setAnimated(false);
        categoryChart.setPrefSize(480, 300);

        timeChart.setTitle("Reports created per month");
        timeChart.setAnimated(false);
        timeChart.setPrefSize(480, 300);

        claimChart.setTitle("Claim outcomes");
        claimChart.setPrefSize(480, 300);

        Label lblGauge = new Label("Return rate (custom drawing - click for details)");
        lblGauge.setFont(Font.font("Arial", FontWeight.BOLD, 13));
        gauge.setOnMouseClicked(e -> Dialogs.info("Return rate = returned found items / all found items\n\n"
                + "The ring is drawn with Canvas and GraphicsContext:\n"
                + "angle of the colored arc = rate x 360 degrees."));
        VBox gaugeBox = new VBox(5);
        gaugeBox.getChildren().addAll(lblGauge, gauge);
        gaugeBox.setAlignment(Pos.CENTER);

        GridPane charts = new GridPane();
        charts.setHgap(15);
        charts.setVgap(15);
        charts.add(categoryChart, 0, 0);
        charts.add(timeChart, 1, 0);
        charts.add(claimChart, 0, 1);
        charts.add(gaugeBox, 1, 1);
        content.getChildren().add(charts);

        setContent(content);
        setFitToWidth(true);

        loadStatistics();
    }

    private HBox createFilterBar() {
        cbCategory.setPromptText("Category");
        cbStatus.setPromptText("Status");
        cbStatus.getItems().addAll(ReportStatus.values());
        dpFrom.setPromptText("from date");
        dpFrom.setPrefWidth(130);
        dpTo.setPromptText("to date");
        dpTo.setPrefWidth(130);
        try {
            cbCategory.getItems().addAll(CategoryService.getAll());
        } catch (SQLException e) {
            Dialogs.dbError(e);
        }

        Button btApply = new Button("Apply filters");
        btApply.setOnAction(e -> loadStatistics());
        Button btClear = new Button("Clear");
        btClear.setOnAction(e -> {
            cbCategory.setValue(null);
            cbStatus.setValue(null);
            dpFrom.setValue(null);
            dpTo.setValue(null);
            loadStatistics();
        });

        HBox bar = new HBox(8);
        bar.getChildren().addAll(new Label("Filters:"), cbCategory, cbStatus, dpFrom, new Label("-"), dpTo,
                btApply, btClear);
        bar.setAlignment(Pos.CENTER_LEFT);
        return bar;
    }

    private VBox createCard(Label lblNumber, String caption, String color) {
        lblNumber.setFont(Font.font("Arial", FontWeight.BOLD, 30));
        lblNumber.setStyle("-fx-text-fill: " + color + ";");
        Label lblCaption = new Label(caption);
        lblCaption.setStyle("-fx-text-fill: #555;");

        VBox card = new VBox(4);
        card.getChildren().addAll(lblNumber, lblCaption);
        card.setPadding(new Insets(12, 20, 12, 20));
        card.setPrefWidth(200);
        card.setStyle("-fx-background-color: white; -fx-background-radius: 8; "
                + "-fx-border-color: #dde3ea; -fx-border-radius: 8;");
        return card;
    }

    // calculates the statistics in a background thread, so the window does not freeze
    private void loadStatistics() {
        SearchCriteria criteria = new SearchCriteria();
        if (Session.getUser().isAdmin()) {
            criteria.setCategory(cbCategory.getValue());
            criteria.setStatus(cbStatus.getValue());
            criteria.setDateFrom(dpFrom.getValue());
            criteria.setDateTo(dpTo.getValue());
        }
        String error = ReportService.checkDates(criteria);
        if (error != null) {
            Dialogs.error(error);
            return;
        }

        // start the animation
        btRefresh.setDisable(true);
        progressBar.setProgress(0);
        lblStatus.setText("Calculating statistics...");
        blink.play();

        Runnable job = new Runnable() {
            @Override
            public void run() {
                try {
                    // background work (no JavaFX component is touched here)
                    ObservableList<ItemReport> reports = ReportService.search(criteria);
                    Platform.runLater(() -> progressBar.setProgress(0.4));

                    ArrayList<Claim> claims = ClaimDatabase.loadAllClaims();
                    Platform.runLater(() -> progressBar.setProgress(0.7));

                    Statistics stats = StatisticsService.calculate(reports, claims);

                    // back on the JavaFX thread to update the screen
                    Platform.runLater(() -> {
                        progressBar.setProgress(1);
                        showStatistics(stats);
                        String time = LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss"));
                        finish("Updated at " + time);
                    });
                } catch (SQLException e) {
                    Platform.runLater(() -> {
                        finish("Failed to load statistics");
                        Dialogs.dbError(e);
                    });
                }
            }
        };

        Thread thread = new Thread(job);
        thread.setDaemon(true);
        thread.start();
    }

    // stop the animation and enable the button again
    private void finish(String message) {
        blink.stop();
        lblStatus.setOpacity(1);
        lblStatus.setText(message);
        btRefresh.setDisable(false);
    }

    private void showStatistics(Statistics stats) {
        // 1. numbers and gauge count up from 0 to their value (30 small steps)
        if (counting != null) {
            counting.stop();   // stop the old animation if Refresh was pressed quickly
        }
        step = 0;
        counting = new Timeline(new KeyFrame(Duration.millis(25), e -> {
            step++;
            double part = step / 30.0;
            lblLost.setText(String.valueOf(Math.round(stats.getLostCount() * part)));
            lblFound.setText(String.valueOf(Math.round(stats.getFoundCount() * part)));
            lblOpenClaims.setText(String.valueOf(Math.round(stats.getOpenClaims() * part)));
            lblReturned.setText(String.valueOf(Math.round(stats.getReturnedCount() * part)));
            gauge.setValues(stats.getReturnRate() * part, stats.getReturnedCount(), stats.getFoundCount());
        }));
        counting.setCycleCount(30);
        counting.play();

        // 2. bar chart: lost and found per category
        XYChart.Series<String, Number> lostSeries = new XYChart.Series<>();
        lostSeries.setName("Lost");
        XYChart.Series<String, Number> foundSeries = new XYChart.Series<>();
        foundSeries.setName("Found");
        for (String category : StatisticsService.allCategories(stats)) {
            lostSeries.getData().add(new XYChart.Data<>(category, valueOf(stats.getLostPerCategory(), category)));
            foundSeries.getData().add(new XYChart.Data<>(category, valueOf(stats.getFoundPerCategory(), category)));
        }
        categoryChart.getData().clear();
        categoryChart.getData().add(lostSeries);
        categoryChart.getData().add(foundSeries);

        // 3. line chart: lost and found per month
        XYChart.Series<String, Number> lostMonths = new XYChart.Series<>();
        lostMonths.setName("Lost");
        XYChart.Series<String, Number> foundMonths = new XYChart.Series<>();
        foundMonths.setName("Found");
        for (String month : StatisticsService.allMonths(stats)) {
            lostMonths.getData().add(new XYChart.Data<>(month, valueOf(stats.getLostPerMonth(), month)));
            foundMonths.getData().add(new XYChart.Data<>(month, valueOf(stats.getFoundPerMonth(), month)));
        }
        timeChart.getData().clear();
        timeChart.getData().add(lostMonths);
        timeChart.getData().add(foundMonths);

        // 4. pie chart: claims per status (click a slice to see its number)
        claimChart.getData().clear();
        for (ClaimStatus status : stats.getClaimsPerStatus().keySet()) {
            int count = stats.getClaimsPerStatus().get(status);
            if (count > 0) {
                PieChart.Data slice = new PieChart.Data(status.toString(), count);
                claimChart.getData().add(slice);
                if (slice.getNode() != null) {
                    slice.getNode().setOnMouseClicked(e ->
                            lblStatus.setText(status + ": " + count + " of " + stats.getTotalClaims() + " claims"));
                }
            }
        }
        if (stats.getTotalClaims() == 0) {
            claimChart.setTitle("Claim outcomes (no claims yet)");
        } else {
            claimChart.setTitle("Claim outcomes (" + stats.getTotalClaims() + " claims)");
        }
    }

    private int valueOf(TreeMap<String, Integer> map, String key) {
        if (map.containsKey(key)) {
            return map.get(key);
        }
        return 0;
    }
}
