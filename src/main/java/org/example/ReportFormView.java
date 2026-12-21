package org.example;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.FileChooser;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.File;
import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDate;

// same window for: new lost report, new found report, edit report
public class ReportFormView extends Stage {

    private ItemReport oldReport;   // null when we create a new one
    private ReportType type;

    private TextField tfTitle = new TextField();
    private ComboBox<Category> cbCategory = new ComboBox<>();
    private TextArea taDescription = new TextArea();
    private TextField tfColor = new TextField();
    private TextField tfBrand = new TextField();
    private TextField tfFeatures = new TextField();
    private DatePicker dpDate = new DatePicker(LocalDate.now());
    private TextField tfLocation = new TextField();
    private TextField tfHeldAt = new TextField();
    private TextField tfPrivate = new TextField();
    private ImageView photoPreview = new ImageView();
    private Label lblError = new Label();

    private File newPhoto;      // photo chosen now (not saved yet)
    private String photoPath;   // photo already saved

    // new report
    public ReportFormView(ReportType type) {
        this.type = type;
        buildWindow();
    }

    // edit report
    public ReportFormView(ItemReport report) {
        this.oldReport = report;
        this.type = report.getType();
        buildWindow();
        fillFields(report);
    }

    private void buildWindow() {
        initModality(Modality.APPLICATION_MODAL);
        initOwner(Main.getStage());
        if (oldReport == null) {
            setTitle("New " + type.toString().toLowerCase() + " item report");
        } else {
            setTitle("Edit " + type.toString().toLowerCase() + " item report");
        }

        // we use an empty report only to get the right labels (Date lost / Date found ...)
        ItemReport labels;
        if (type == ReportType.LOST) {
            labels = new LostReport();
        } else {
            labels = new FoundReport();
        }

        Label lblTitle = new Label(getTitle());
        lblTitle.setFont(Font.font("Arial", FontWeight.BOLD, 18));

        try {
            cbCategory.getItems().addAll(CategoryService.getAll());
        } catch (SQLException e) {
            Dialogs.dbError(e);
        }
        taDescription.setPrefRowCount(3);
        taDescription.setWrapText(true);
        tfTitle.setPrefWidth(320);
        tfFeatures.setPromptText("ex: scratch on the back, sticker, engraving");
        tfPrivate.setPromptText("serial number, ID number... (not shown to others)");
        tfHeldAt.setPromptText("where the item is kept now");

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.add(new Label("Title *"), 0, 0);
        grid.add(tfTitle, 1, 0);
        grid.add(new Label("Category *"), 0, 1);
        grid.add(cbCategory, 1, 1);
        grid.add(new Label("Description"), 0, 2);
        grid.add(taDescription, 1, 2);
        grid.add(new Label("Color"), 0, 3);
        grid.add(tfColor, 1, 3);
        grid.add(new Label("Brand"), 0, 4);
        grid.add(tfBrand, 1, 4);
        grid.add(new Label("Distinguishing features"), 0, 5);
        grid.add(tfFeatures, 1, 5);
        grid.add(new Label(labels.getDateLabel() + " *"), 0, 6);
        grid.add(dpDate, 1, 6);
        grid.add(new Label(labels.getLocationLabel() + " *"), 0, 7);
        grid.add(tfLocation, 1, 7);
        if (type == ReportType.FOUND) {
            grid.add(new Label("Currently held at"), 0, 8);
            grid.add(tfHeldAt, 1, 8);
            grid.add(new Label("Private details"), 0, 9);
            grid.add(tfPrivate, 1, 9);
        } else {
            grid.add(new Label("Private details"), 0, 8);
            grid.add(tfPrivate, 1, 8);
        }

        // photo part
        photoPreview.setFitWidth(160);
        photoPreview.setFitHeight(120);
        photoPreview.setPreserveRatio(true);
        Button btChoosePhoto = new Button("Choose photo...");
        Button btRemovePhoto = new Button("Remove photo");
        btChoosePhoto.setOnAction(e -> choosePhoto());
        btRemovePhoto.setOnAction(e -> {
            newPhoto = null;
            photoPath = null;
            photoPreview.setImage(null);
        });
        HBox photoButtons = new HBox(8);
        photoButtons.getChildren().addAll(btChoosePhoto, btRemovePhoto);
        VBox photoBox = new VBox(8);
        photoBox.getChildren().addAll(new Label("Photo"), photoPreview, photoButtons);

        lblError.setTextFill(Color.RED);
        lblError.setWrapText(true);

        Button btSave;
        if (oldReport == null) {
            btSave = new Button("Create report");
        } else {
            btSave = new Button("Save changes");
        }
        btSave.setDefaultButton(true);
        Button btCancel = new Button("Cancel");
        btCancel.setCancelButton(true);   // Escape = cancel
        btSave.setOnAction(e -> save());
        btCancel.setOnAction(e -> close());
        HBox buttons = new HBox(10);
        buttons.getChildren().addAll(btSave, btCancel);
        buttons.setAlignment(Pos.CENTER_RIGHT);

        HBox center = new HBox(25);
        center.getChildren().addAll(grid, photoBox);

        VBox root = new VBox(15);
        root.getChildren().addAll(lblTitle, center, lblError, buttons);
        root.setPadding(new Insets(20));
        setScene(new Scene(new ScrollPane(root), 820, 560));
    }

    private void fillFields(ItemReport r) {
        tfTitle.setText(r.getTitle());
        cbCategory.setValue(r.getCategory());
        taDescription.setText(r.getDescription());
        tfColor.setText(r.getColor());
        tfBrand.setText(r.getBrand());
        tfFeatures.setText(r.getFeatures());
        dpDate.setValue(r.getItemDate());
        tfLocation.setText(r.getLocation());
        tfPrivate.setText(r.getPrivateDetails());
        if (r instanceof FoundReport) {
            FoundReport found = (FoundReport) r;
            tfHeldAt.setText(found.getHeldAt());
        }

        photoPath = r.getPhotoPath();
        String url = ImageStore.toUrl(photoPath);
        if (url != null) {
            photoPreview.setImage(new Image(url, 160, 120, true, true, true));
        }
    }

    private void choosePhoto() {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Choose a photo");
        chooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("Images", "*.png", "*.jpg", "*.jpeg", "*.gif", "*.bmp"));
        File file = chooser.showOpenDialog(this);
        if (file != null) {
            newPhoto = file;
            photoPreview.setImage(new Image(file.toURI().toString(), 160, 120, true, true, true));
        }
    }

    // returns the text without spaces, or null if the field is empty
    private String getText(String text) {
        if (text == null || text.trim().isEmpty()) {
            return null;
        }
        return text.trim();
    }

    // creates a report object from what the user typed
    private ItemReport readForm() {
        ItemReport r;
        if (type == ReportType.FOUND) {
            FoundReport found = new FoundReport();
            found.setHeldAt(getText(tfHeldAt.getText()));
            r = found;
        } else {
            r = new LostReport();
        }

        if (oldReport != null) {
            r.setId(oldReport.getId());
            r.setOwnerId(oldReport.getOwnerId());
            r.setStatus(oldReport.getStatus());
        }
        r.setTitle(getText(tfTitle.getText()));
        r.setCategory(cbCategory.getValue());
        r.setDescription(getText(taDescription.getText()));
        r.setColor(getText(tfColor.getText()));
        r.setBrand(getText(tfBrand.getText()));
        r.setFeatures(getText(tfFeatures.getText()));
        r.setItemDate(dpDate.getValue());
        r.setLocation(getText(tfLocation.getText()));
        r.setPrivateDetails(getText(tfPrivate.getText()));
        r.setPhotoPath(photoPath);
        return r;
    }

    private void save() {
        ItemReport report = readForm();

        // 1. check the fields before copying the photo
        String error = report.validate();
        if (error != null) {
            lblError.setText(error);
            return;
        }

        // 2. check and copy the new photo (if the user chose one)
        if (newPhoto != null) {
            error = ImageStore.checkPhoto(newPhoto);
            if (error != null) {
                lblError.setText(error);
                return;
            }
            try {
                report.setPhotoPath(ImageStore.save(newPhoto));
            } catch (IOException e) {
                lblError.setText("Could not save the photo: " + e.getMessage());
                return;
            }
        }

        // 3. save in the database
        try {
            if (oldReport == null) {
                error = ReportService.create(report);
            } else {
                error = ReportService.update(report);
            }
        } catch (SQLException e) {
            lblError.setText("Database error: " + e.getMessage());
            return;
        }

        if (error != null) {
            lblError.setText(error);
            return;
        }
        if (oldReport == null) {
            Dialogs.info("Report #" + report.getId() + " created");
        } else {
            Dialogs.info("Report updated");
        }
        close();
    }
}