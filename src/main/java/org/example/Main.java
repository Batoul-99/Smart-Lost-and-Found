package org.example;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class Main extends Application {

    private static Stage stage;

    @Override
    public void start(Stage primaryStage) {
        stage = primaryStage;
        stage.setTitle("Smart Lost & Found");
        showLogin();
        stage.show();
    }

    public static void showLogin() {
        stage.setScene(new Scene(new LoginView(), 420, 380));
        stage.setResizable(false);
        stage.centerOnScreen();
    }

    public static void showMain() {
        MainView mainView = new MainView();
        Scene scene = new Scene(mainView, 1180, 700);
        mainView.addShortcuts(scene);
        stage.setScene(scene);
        stage.setResizable(true);
        stage.centerOnScreen();
    }

    public static Stage getStage() {
        return stage;
    }

    public static void main(String[] args) {
        launch(args);
    }
}