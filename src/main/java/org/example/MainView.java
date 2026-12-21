package org.example;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

public class MainView extends BorderPane {

    private Button btBrowse = createMenuButton("Browse reports");
    private Button btMyReports = createMenuButton("My reports");
    private Button btNewLost = createMenuButton("Report a lost item");
    private Button btNewFound = createMenuButton("Report a found item");
    private Button btCategories = createMenuButton("Categories");
    private Button btClaims = createMenuButton("My Claims");
    private Button btNotifications = createMenuButton("Notifications");
    private Button btDashboard = createMenuButton("Dashboard");
    private Button btJson = createMenuButton("Import / Export JSON");

    private ReportListView currentList;   // the list on the screen now (to refresh it after a change)

    public MainView() {
        User user = Session.getUser();

        // ---------- top bar ----------
        Label lblApp = new Label("Smart Lost & Found");
        lblApp.setFont(Font.font("Arial", FontWeight.BOLD, 20));
        lblApp.setStyle("-fx-text-fill: white;");

        Label lblUser = new Label(user.getFullName() + "  (" + user.getRole() + ")");
        lblUser.setStyle("-fx-text-fill: white;");

        Button btLogout = new Button("Sign out");
        btLogout.setOnAction(e -> {
            NotificationService.notificationChanges.removeListener(notificationListener);
            AuthService.logout();
            Main.showLogin();
        });

        Region space = new Region();
        HBox.setHgrow(space, Priority.ALWAYS);

        HBox topBar = new HBox(15);
        topBar.getChildren().addAll(lblApp, space, lblUser, btLogout);
        topBar.setAlignment(Pos.CENTER_LEFT);
        topBar.setPadding(new Insets(10, 15, 10, 15));
        topBar.setStyle("-fx-background-color: #2f5d8a;");
        setTop(topBar);

        // hyde left menu
        VBox menu = new VBox(8);
        menu.getChildren().addAll(btBrowse, btMyReports, btNewLost, btNewFound);
        if (user.isAdmin()) {
            menu.getChildren().add(btCategories);
            btClaims.setText("Manage Claims");
        }
        else {
            btClaims.setText("My Claims");
        }
        menu.getChildren().add(btClaims);
        menu.getChildren().add(btNotifications);
        menu.getChildren().add(btDashboard);
        menu.getChildren().add(btJson);

        Label lblShortcuts = new Label("Shortcuts:\nCtrl+L  new lost\nCtrl+F  new found\nCtrl+B  browse\nCtrl+M  my reports\nCtrl+K claims\nCtrl+N notifications\nCtrl+D dashboard\nCtrl+J JSON");
        lblShortcuts.setStyle("-fx-text-fill: #666; -fx-font-size: 11px;");
        menu.getChildren().add(lblShortcuts);
        menu.setPadding(new Insets(15));
        menu.setPrefWidth(190);
        menu.setStyle("-fx-background-color: #eef2f6;");
        setLeft(menu);

        btBrowse.setOnAction(e -> showList(false));
        btMyReports.setOnAction(e -> showList(true));
        btNewLost.setOnAction(e -> openNewReport(ReportType.LOST));
        btNewFound.setOnAction(e -> openNewReport(ReportType.FOUND));
        btCategories.setOnAction(e -> showScreen(new CategoryView(), btCategories));
        btDashboard.setOnAction(e -> showScreen(new DashboardView(), btDashboard));
        btJson.setOnAction(e -> showScreen(new JsonView(), btJson));
        btClaims.setOnAction(e -> {
            ClaimListView view = new ClaimListView();
            view.showAndWait();

            if (currentList != null) {
                currentList.refresh();
            }
        });

        btNotifications.setOnAction(e -> {
            NotificationView view = new NotificationView();
            view.showAndWait();

            refreshNotificationCount();
        });

        showList(false);
        refreshNotificationCount();

        NotificationService.notificationChanges.addListener(notificationListener);
    }

    private final javafx.beans.value.ChangeListener<Number>
            notificationListener = (obs, oldValue, newValue) ->
            {refreshNotificationCount();
    };

    // keyboard shortcuts: Ctrl + L / F / B / M
    public void addShortcuts(Scene scene) {
        scene.setOnKeyPressed(e -> {
            if (e.isControlDown()) {
                if (e.getCode() == KeyCode.L) {
                    openNewReport(ReportType.LOST);
                } else if (e.getCode() == KeyCode.F) {
                    openNewReport(ReportType.FOUND);
                } else if (e.getCode() == KeyCode.B) {
                    showList(false);
                } else if (e.getCode() == KeyCode.M) {
                    showList(true);
                }else if(e.getCode()== KeyCode.K){
                    btClaims.fire();
                    e.consume();
                }else if (e.getCode() == KeyCode.N) {
                    btNotifications.fire();
                    e.consume();
                } else if (e.getCode() == KeyCode.D) {
                    btDashboard.fire();
                    e.consume();
                } else if (e.getCode() == KeyCode.J) {
                    btJson.fire();
                    e.consume();
                }
            }
        });
    }

    private void showList(boolean onlyMine) {
        currentList = new ReportListView(onlyMine);
        if (onlyMine) {
            showScreen(currentList, btMyReports);
        } else {
            showScreen(currentList, btBrowse);
        }
    }

    private void openNewReport(ReportType type) {
        ReportFormView form = new ReportFormView(type);
        form.showAndWait();   // waits until the form is closed
        if (currentList != null) {
            currentList.refresh();
        }
    }

    private void showScreen(Node screen, Button selectedButton) {
        btBrowse.setStyle("");
        btMyReports.setStyle("");
        btNewLost.setStyle("");
        btNewFound.setStyle("");
        btCategories.setStyle("");
        btDashboard.setStyle("");
        btJson.setStyle("");
        selectedButton.setStyle("-fx-font-weight: bold; -fx-base: #cfe0f1;");

        if (!(screen instanceof ReportListView)) {
            currentList = null;
        }
        setCenter(screen);
    }

    private Button createMenuButton(String text) {
        Button button = new Button(text);
        button.setMaxWidth(Double.MAX_VALUE);
        button.setAlignment(Pos.CENTER_LEFT);
        return button;
    }

    private void refreshNotificationCount() {
        try {
            int count = NotificationService.countUnread();
            if (count > 0)
                btNotifications.setText("Notifications (" + count + ")");
            else
                btNotifications.setText("Notifications");

        } catch (java.sql.SQLException e) {
            Dialogs.dbError(e);
        }
    }
}