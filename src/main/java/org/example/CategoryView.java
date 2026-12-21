package org.example;

import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

import java.sql.SQLException;

// admin screen to add / rename / delete categories
public class CategoryView extends VBox {

    private ListView<Category> listView = new ListView<>();
    private TextField tfName = new TextField();
    private TextField tfDescription = new TextField();

    public CategoryView() {
        setSpacing(12);
        setPadding(new Insets(15));

        Label lblTitle = new Label("Categories");
        lblTitle.setFont(Font.font("Arial", FontWeight.BOLD, 18));

        listView.setPrefHeight(300);
        // when we click a category, show it in the text fields
        listView.setOnMouseClicked(e -> showSelected());
        listView.setOnKeyReleased(e -> showSelected());

        GridPane form = new GridPane();
        form.setHgap(10);
        form.setVgap(10);
        form.add(new Label("Name:"), 0, 0);
        form.add(tfName, 1, 0);
        form.add(new Label("Description:"), 0, 1);
        form.add(tfDescription, 1, 1);
        tfDescription.setPrefWidth(320);

        Button btAdd = new Button("Add new");
        Button btSave = new Button("Save changes to selected");
        Button btDelete = new Button("Delete selected");

        btAdd.setOnAction(e -> addCategory());
        btSave.setOnAction(e -> updateCategory());
        btDelete.setOnAction(e -> deleteCategory());

        HBox buttons = new HBox(10);
        buttons.getChildren().addAll(btAdd, btSave, btDelete);

        getChildren().addAll(lblTitle, listView, form, buttons);
        loadCategories();
    }

    private void showSelected() {
        Category category = listView.getSelectionModel().getSelectedItem();
        if (category == null) {
            return;
        }
        tfName.setText(category.getName());
        if (category.getDescription() == null) {
            tfDescription.setText("");
        } else {
            tfDescription.setText(category.getDescription());
        }
    }

    private void loadCategories() {
        try {
            listView.getItems().setAll(CategoryService.getAll());
        } catch (SQLException e) {
            Dialogs.dbError(e);
        }
    }

    private void addCategory() {
        try {
            String error = CategoryService.add(tfName.getText(), tfDescription.getText());
            if (error != null) {
                Dialogs.error(error);
                return;
            }
            clearAndReload();
        } catch (SQLException e) {
            Dialogs.dbError(e);
        }
    }

    private void updateCategory() {
        Category selected = listView.getSelectionModel().getSelectedItem();
        if (selected == null) {
            Dialogs.info("Select a category first");
            return;
        }
        try {
            String error = CategoryService.update(selected, tfName.getText(), tfDescription.getText());
            if (error != null) {
                Dialogs.error(error);
                return;
            }
            clearAndReload();
        } catch (SQLException e) {
            Dialogs.dbError(e);
        }
    }

    private void deleteCategory() {
        Category selected = listView.getSelectionModel().getSelectedItem();
        if (selected == null) {
            Dialogs.info("Select a category first");
            return;
        }
        if (!Dialogs.confirm("Delete the category \"" + selected.getName() + "\"?")) {
            return;
        }
        try {
            String error = CategoryService.delete(selected);
            if (error != null) {
                Dialogs.error(error);
                return;
            }
            clearAndReload();
        } catch (SQLException e) {
            Dialogs.dbError(e);
        }
    }

    private void clearAndReload() {
        tfName.clear();
        tfDescription.clear();
        loadCategories();
    }
}