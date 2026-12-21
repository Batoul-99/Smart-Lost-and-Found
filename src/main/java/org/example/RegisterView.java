package org.example;

import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.sql.SQLException;

public class RegisterView extends Stage {

    public RegisterView() {
        initModality(Modality.APPLICATION_MODAL);   // blocks the login window until closed
        initOwner(Main.getStage());
        setTitle("Create an account");

        Label lblTitle = new Label("New account");
        lblTitle.setFont(Font.font("Arial", FontWeight.BOLD, 18));

        TextField tfUsername = new TextField();
        TextField tfFullName = new TextField();
        TextField tfEmail = new TextField();
        PasswordField pfPassword = new PasswordField();
        PasswordField pfConfirm = new PasswordField();

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.add(new Label("Username:"), 0, 0);
        grid.add(tfUsername, 1, 0);
        grid.add(new Label("Full name:"), 0, 1);
        grid.add(tfFullName, 1, 1);
        grid.add(new Label("Email:"), 0, 2);
        grid.add(tfEmail, 1, 2);
        grid.add(new Label("Password:"), 0, 3);
        grid.add(pfPassword, 1, 3);
        grid.add(new Label("Confirm password:"), 0, 4);
        grid.add(pfConfirm, 1, 4);

        Label lblHint = new Label("Password: at least 6 characters, letters and numbers");
        lblHint.setTextFill(Color.GRAY);

        Label lblError = new Label();
        lblError.setTextFill(Color.RED);
        lblError.setWrapText(true);

        Button btRegister = new Button("Register");
        btRegister.setDefaultButton(true);   // Enter = click Register

        btRegister.setOnAction(e -> {
            try {
                String error = AuthService.register(tfUsername.getText(), tfFullName.getText(),
                        tfEmail.getText(), pfPassword.getText(), pfConfirm.getText());
                if (error == null) {
                    Dialogs.info("Account created, you can sign in now.");
                    close();
                } else {
                    lblError.setText(error);
                }
            } catch (SQLException ex) {
                lblError.setText("Database error: " + ex.getMessage());
            }
        });

        VBox root = new VBox(12);
        root.setPadding(new Insets(20));
        root.getChildren().addAll(lblTitle, grid, lblHint, btRegister, lblError);
        setScene(new Scene(root, 420, 360));
    }
}