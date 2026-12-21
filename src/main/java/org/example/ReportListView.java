package org.example;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

import java.sql.SQLException;
import java.time.LocalDate;

public class ReportListView extends VBox {

    private boolean onlyMine;

    // filters
    private TextField tfKeyword = new TextField();
    private ComboBox<ReportType> cbType = new ComboBox<>();
    private ComboBox<Category> cbCategory = new ComboBox<>();
    private ComboBox<ReportStatus> cbStatus = new ComboBox<>();
    private TextField tfColor = new TextField();
    private TextField tfLocation = new TextField();
    private DatePicker dpFrom = new DatePicker();
    private DatePicker dpTo = new DatePicker();

    private TableView<ItemReport> table = new TableView<>();
    private ObservableList<ItemReport> reports = FXCollections.observableArrayList();
    private Label lblCount = new Label();

    public ReportListView(boolean onlyMine) {
        this.onlyMine = onlyMine;
        setSpacing(10);
        setPadding(new Insets(15));

        Label lblTitle;
        if (onlyMine) {
            lblTitle = new Label("My reports");
        } else {
            lblTitle = new Label("All lost and found reports");
        }
        lblTitle.setFont(Font.font("Arial", FontWeight.BOLD, 18));

        setupFilters();
        setupTable();

        Button btOpen = new Button("Open details");
        btOpen.setOnAction(e -> openSelected());
        Button btRefresh = new Button("Refresh");
        btRefresh.setOnAction(e -> refresh());
        HBox bottom = new HBox(10);
        bottom.getChildren().addAll(btOpen, btRefresh, lblCount);
        bottom.setAlignment(Pos.CENTER_LEFT);

        VBox.setVgrow(table, Priority.ALWAYS);
        getChildren().addAll(lblTitle, createFilterBar(), table, bottom);
        refresh();
    }

    private void setupFilters() {
        tfKeyword.setPromptText("keyword (title, description, brand...)");
        tfKeyword.setPrefWidth(250);
        cbType.getItems().addAll(ReportType.values());
        cbType.setPromptText("Type");
        cbStatus.getItems().addAll(ReportStatus.values());
        cbStatus.setPromptText("Status");
        cbCategory.setPromptText("Category");
        try {
            cbCategory.getItems().addAll(CategoryService.getAll());
        } catch (SQLException e) {
            Dialogs.dbError(e);
        }
        tfColor.setPromptText("color");
        tfColor.setPrefWidth(90);
        tfLocation.setPromptText("location");
        tfLocation.setPrefWidth(130);
        dpFrom.setPromptText("from date");
        dpFrom.setPrefWidth(130);
        dpTo.setPromptText("to date");
        dpTo.setPrefWidth(130);

        // when a combo box or a date changes, search again directly
        cbType.setOnAction(e -> refresh());
        cbCategory.setOnAction(e -> refresh());
        cbStatus.setOnAction(e -> refresh());
        dpFrom.setOnAction(e -> refresh());
        dpTo.setOnAction(e -> refresh());

        // Enter in a text field = search
        tfKeyword.setOnAction(e -> refresh());
        tfColor.setOnAction(e -> refresh());
        tfLocation.setOnAction(e -> refresh());

        // Escape clears the keyword
        tfKeyword.setOnKeyPressed(e -> {
            if (e.getCode() == KeyCode.ESCAPE) {
                tfKeyword.clear();
                refresh();
            }
        });
    }

    private FlowPane createFilterBar() {
        Button btSearch = new Button("Search");
        btSearch.setDefaultButton(true);   // Enter = click Search
        btSearch.setOnAction(e -> refresh());
        Button btClear = new Button("Clear filters");
        btClear.setOnAction(e -> clearFilters());

        FlowPane bar = new FlowPane(8, 8);
        bar.getChildren().addAll(tfKeyword, cbType, cbCategory, cbStatus, tfColor, tfLocation,
                dpFrom, new Label("-"), dpTo, btSearch, btClear);
        bar.setAlignment(Pos.CENTER_LEFT);
        return bar;
    }

    private void setupTable() {
        // Photo column: shows a small picture
        TableColumn<ItemReport, String> photoColumn = new TableColumn<>("Photo");
        photoColumn.setCellValueFactory(new PropertyValueFactory<>("photoPath"));
        photoColumn.setCellFactory(column -> new TableCell<ItemReport, String>() {
            @Override
            protected void updateItem(String path, boolean empty) {
                super.updateItem(path, empty);
                if (empty) {
                    setText(null);
                    setGraphic(null);
                    return;
                }
                String url = ImageStore.toUrl(path);
                if (url == null) {
                    setText("-");
                    setGraphic(null);
                } else {
                    // last "true" = load the image in the background
                    ImageView imageView = new ImageView(new Image(url, 48, 48, true, true, true));
                    setText(null);
                    setGraphic(imageView);
                }
            }
        });
        photoColumn.setPrefWidth(60);

        TableColumn<ItemReport, ReportType> typeColumn = new TableColumn<>("Type");
        typeColumn.setCellValueFactory(new PropertyValueFactory<>("type"));
        typeColumn.setPrefWidth(60);

        TableColumn<ItemReport, String> titleColumn = new TableColumn<>("Title");
        titleColumn.setCellValueFactory(new PropertyValueFactory<>("title"));
        titleColumn.setPrefWidth(200);

        TableColumn<ItemReport, String> categoryColumn = new TableColumn<>("Category");
        categoryColumn.setCellValueFactory(new PropertyValueFactory<>("categoryName"));
        categoryColumn.setPrefWidth(150);

        TableColumn<ItemReport, String> colorColumn = new TableColumn<>("Color");
        colorColumn.setCellValueFactory(new PropertyValueFactory<>("color"));
        colorColumn.setPrefWidth(70);

        TableColumn<ItemReport, String> locationColumn = new TableColumn<>("Location");
        locationColumn.setCellValueFactory(new PropertyValueFactory<>("location"));
        locationColumn.setPrefWidth(170);

        TableColumn<ItemReport, LocalDate> dateColumn = new TableColumn<>("Date");
        dateColumn.setCellValueFactory(new PropertyValueFactory<>("itemDate"));
        dateColumn.setPrefWidth(90);

        // Status column: colored text
        TableColumn<ItemReport, ReportStatus> statusColumn = new TableColumn<>("Status");
        statusColumn.setCellValueFactory(new PropertyValueFactory<>("status"));
        statusColumn.setCellFactory(column -> new TableCell<ItemReport, ReportStatus>() {
            @Override
            protected void updateItem(ReportStatus status, boolean empty) {
                super.updateItem(status, empty);
                if (empty || status == null) {
                    setText(null);
                    setStyle("");
                } else {
                    setText(status.toString());
                    setStyle("-fx-font-weight: bold; -fx-text-fill: " + StatusColors.of(status) + ";");
                }
            }
        });
        statusColumn.setPrefWidth(80);

        TableColumn<ItemReport, String> updatedColumn = new TableColumn<>("Last update");
        updatedColumn.setCellValueFactory(new PropertyValueFactory<>("updatedText"));
        updatedColumn.setPrefWidth(120);

        table.getColumns().addAll(photoColumn, typeColumn, titleColumn, categoryColumn, colorColumn,
                locationColumn, dateColumn, statusColumn, updatedColumn);
        table.setPlaceholder(new Label("No report found"));
        table.setItems(reports);

        // double click on a row = open it
        table.setOnMouseClicked(e -> {
            if (e.getClickCount() == 2) {
                ItemReport selected = table.getSelectionModel().getSelectedItem();
                if (selected != null) {
                    openDetails(selected);
                }
            }
        });

        // Enter on the selected row = open it
        table.setOnKeyPressed(e -> {
            if (e.getCode() == KeyCode.ENTER) {
                openSelected();
            }
        });
    }

    public void refresh() {
        SearchCriteria criteria = new SearchCriteria();
        criteria.setKeyword(tfKeyword.getText());
        criteria.setType(cbType.getValue());
        criteria.setCategory(cbCategory.getValue());
        criteria.setStatus(cbStatus.getValue());
        criteria.setColor(tfColor.getText());
        criteria.setLocation(tfLocation.getText());
        criteria.setDateFrom(dpFrom.getValue());
        criteria.setDateTo(dpTo.getValue());

        String error = ReportService.checkDates(criteria);
        if (error != null) {
            Dialogs.error(error);
            return;
        }

        try {
            if (onlyMine) {
                reports.setAll(ReportService.myReports(criteria));
            } else {
                reports.setAll(ReportService.search(criteria));
            }
            lblCount.setText(reports.size() + " report(s)");
        } catch (SQLException e) {
            Dialogs.dbError(e);
        }
    }

    private void clearFilters() {
        tfKeyword.clear();
        tfColor.clear();
        tfLocation.clear();
        cbType.setValue(null);
        cbCategory.setValue(null);
        cbStatus.setValue(null);
        dpFrom.setValue(null);
        dpTo.setValue(null);
        refresh();
    }

    private void openSelected() {
        ItemReport selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) {
            Dialogs.info("Select a report first");
            return;
        }
        openDetails(selected);
    }

    private void openDetails(ItemReport report) {
        // we send "this" so the details window can refresh this list after a change
        ReportDetailsView details = new ReportDetailsView(report.getId(), this);
        details.show();
    }
}