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
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;

public class NotificationView extends Stage {
    private TableView<Notification> table = new TableView<>();

    private Label lunread = new Label();
    private Label ldetails = new Label("Select a notification.");

    private Button btnRefresh = new Button("Refresh");
    private Button btnRead = new Button("Mark as Read");
    private Button btnReadAll = new Button("Mark All as Read");
    private Button btnClose = new Button("Close");

    private ListView<String> lvActivity = new ListView<>();
    private Button btnRefreshActivity = new Button("Refresh Activity");



    public NotificationView() {

        initOwner(Main.getStage());
        initModality(Modality.APPLICATION_MODAL);

        setTitle("My Notifications");

        VBox vb = new VBox(15);
        vb.setPadding(new Insets(20));

        Label ltitle = new Label("My Notifications");
        ltitle.setStyle("-fx-font-size: 22px; -fx-font-weight: bold;");

        lunread.setStyle("-fx-text-fill: #2f5d8a; -fx-font-weight: bold;");

        createTable();
        table.setPrefHeight(300);
        ldetails.setWrapText(true);

        ScrollPane sp = new ScrollPane(ldetails);
        sp.setFitToWidth(true);
        sp.setPrefHeight(130);

        HBox hb = new HBox(10);
        hb.setAlignment(Pos.CENTER_LEFT);
        hb.getChildren().addAll(btnRefresh, btnRead, btnReadAll, btnClose);

        btnRead.setDisable(true);
        btnReadAll.setDisable(true);


        btnRefresh.setOnAction(e -> {
            loadNotifications();
        });

        btnRead.setOnAction(e -> {
            markAsRead();
        });

        btnReadAll.setOnAction(e -> {
            markAllAsRead();
        });

        btnClose.setOnAction(e -> {
            close();
        });


        // select hon la listener
        table.getSelectionModel().selectedItemProperty().addListener(
                (obs, oldNotification, newNotification) -> {
                    showDetails(newNotification);
                    if (newNotification == null)
                        btnRead.setDisable(true);
                    else
                        btnRead.setDisable(newNotification.isRead());
                });


        // Existing notifications content
        vb.getChildren().addAll(ltitle, lunread, table,new Label("Notification Details:"), sp, hb);
        // Recent Activity content
        VBox vbActivity = new VBox(15);
        vbActivity.setPadding(new Insets(20));

        Label lactivity = new Label("Recent Activity");
        lactivity.setStyle("-fx-font-size: 22px; -fx-font-weight: bold;");

        lvActivity.setPrefHeight(450);
        btnRefreshActivity.setOnAction(e -> {
            loadRecentActivity();
        });

        Button btnCloseActivity = new Button("Close");
        btnCloseActivity.setOnAction(e -> {
            close();
        });

        HBox hbActivity = new HBox(10);
        hbActivity.getChildren().addAll(btnRefreshActivity, btnCloseActivity);
        vbActivity.getChildren().addAll(lactivity, lvActivity, hbActivity);


    // Creating tabs
        Tab tabNotifications = new Tab("Notifications", vb);
        Tab tabActivity = new Tab("Recent Activity", vbActivity);

        tabNotifications.setClosable(false);
        tabActivity.setClosable(false);

        TabPane tabs = new TabPane();
        tabs.getTabs().addAll(tabNotifications, tabActivity);


     // Listener to refresh data when switching tabs
        tabs.getSelectionModel().selectedItemProperty().addListener(
                (obs, oldTab, newTab) -> {
                    if (newTab == tabActivity)
                        loadRecentActivity();

                    else if (newTab == tabNotifications)
                        loadNotifications();
                });


        setScene(new Scene(tabs, 900, 650));
        loadNotifications();
    }


    // Create table
    private void createTable() {
        TableColumn<Notification, String> colType = new TableColumn<>("Type");

        colType.setCellValueFactory(data ->
                new SimpleStringProperty(data.getValue().getType().toString()));


        TableColumn<Notification, String> colMessage =
                new TableColumn<>("Message");

        colMessage.setCellValueFactory(data ->
                new SimpleStringProperty(data.getValue().getMessage()));

        TableColumn<Notification, String> colRead =
                new TableColumn<>("Status");

        colRead.setCellValueFactory(data ->
                new SimpleStringProperty(data.getValue().isRead() ? "Read" : "Unread"));

        TableColumn<Notification, String> colDate =
                new TableColumn<>("Date");

        colDate.setCellValueFactory(data ->
                new SimpleStringProperty(data.getValue().getCreatedAt().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"))));

        colType.setPrefWidth(150);
        colMessage.setPrefWidth(420);
        colRead.setPrefWidth(90);
        colDate.setPrefWidth(170);

        table.getColumns().addAll(colType, colMessage, colRead, colDate);


        // Display unread notifications in bold
        table.setRowFactory(tv -> new TableRow<Notification>() {

            @Override
            protected void updateItem(Notification notification, boolean empty) {
                super.updateItem(notification, empty);

                if (empty || notification == null)
                    setStyle("");

                else if (!notification.isRead())
                    setStyle("-fx-font-weight: bold;");

                else
                    setStyle("");
            }
        });
    }


    // Retrieve notifications from database
    private void loadNotifications() {

        try {
            ArrayList<Notification> notifications = NotificationService.loadMyNotifications();

            table.getSelectionModel().clearSelection();
            table.getItems().clear();
            table.getItems().addAll(notifications);

            int count = NotificationService.countUnread();

            lunread.setText("Unread notifications: " + count);
            btnRead.setDisable(true);
            btnReadAll.setDisable(count == 0);

            ldetails.setText("Select a notification.");

        } catch (SQLException e) {
            Dialogs.dbError(e);

        } catch (SecurityException e) {
            Dialogs.error(e.getMessage());
        }
    }


    // to  display notification details
    private void showDetails(Notification notification) {
        if (notification == null) {
            ldetails.setText("Select a notification.");
            return;
        }

        String details ="Type: " + notification.getType() + "\n\nMessage: " + notification.getMessage() +"\n\nStatus: " +(notification.isRead() ? "Read" : "Unread") + "\nDate: " + notification.getCreatedAt();
        ldetails.setText(details);
    }


    // Mark selected notification as read
    private void markAsRead() {
        Notification selected =table.getSelectionModel().getSelectedItem();

        if (selected == null)
            return;

        try {
            NotificationService.markAsRead(selected.getId());
            loadNotifications();

        } catch (SQLException e) {
            Dialogs.dbError(e);

        } catch (SecurityException e) {
            Dialogs.error(e.getMessage());
        }
    }


    // Mark all notifications as read
    private void markAllAsRead() {
        try {
            NotificationService.markAllAsRead();
            loadNotifications();

        } catch (SQLException e) {
            Dialogs.dbError(e);

        } catch (SecurityException e) {
            Dialogs.error(e.getMessage());
        }
    }

    // Load recent activities
    private void loadRecentActivity() {
        try {
            ArrayList<String> activities =NotificationService.loadMyRecentActivity();
            lvActivity.getItems().clear();
            lvActivity.getItems().addAll(activities);
        } catch (SQLException e) {
            Dialogs.dbError(e);
        } catch (SecurityException e) {
            Dialogs.error(e.getMessage());
        }
    }

}
