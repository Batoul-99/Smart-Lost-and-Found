package org.example;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Hyperlink;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

import java.sql.SQLException;

public class LoginView extends VBox {

    public LoginView() {
        setSpacing(18);
        setPadding(new Insets(30));
        setAlignment(Pos.CENTER);

        Label lblTitle = new Label("Smart Lost & Found");
        lblTitle.setFont(Font.font("Arial", FontWeight.BOLD, 24));
        Label lblSubtitle = new Label("Sign in to continue");

        TextField tfUsername = new TextField();
        tfUsername.setPromptText("username");
        PasswordField pfPassword = new PasswordField();
        pfPassword.setPromptText("password");

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setAlignment(Pos.CENTER);
        grid.add(new Label("Username:"), 0, 0);
        grid.add(tfUsername, 1, 0);
        grid.add(new Label("Password:"), 0, 1);
        grid.add(pfPassword, 1, 1);

        Button btLogin = new Button("Sign in");
        btLogin.setPrefWidth(160);

        Label lblError = new Label();
        lblError.setTextFill(Color.RED);
        lblError.setWrapText(true);

        Hyperlink linkRegister = new Hyperlink("No account? Register");

        btLogin.setOnAction(e -> {
            try {
                String error = AuthService.login(tfUsername.getText(), pfPassword.getText());
                if (error == null) {
                    Main.showMain();
                } else {
                    lblError.setText(error);
                    pfPassword.clear();
                }
            } catch (SQLException ex) {
                lblError.setText("Cannot connect to the database: " + ex.getMessage());
            }
        });

        // Enter in the text fields = click Sign in
        tfUsername.setOnAction(e -> btLogin.fire());
        pfPassword.setOnAction(e -> btLogin.fire());

        linkRegister.setOnAction(e -> {
            RegisterView registerView = new RegisterView();
            registerView.showAndWait();
        });

        getChildren().addAll(lblTitle, lblSubtitle, grid, btLogin, lblError, linkRegister);
    }
}