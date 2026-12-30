
package com.inventory.ui;

import com.inventory.database.StockHistoryDAO;
import com.inventory.database.StockHistoryDAO.StockMovement;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.sql.SQLException;

public class StockHistoryView {

    private final ObservableList<StockMovement> movements =
            FXCollections.observableArrayList();

    public void show(Stage stage) {

        BorderPane root = new BorderPane();
        root.setStyle("-fx-background-color: #F4F6FA;");

        Label title = new Label("Stock Movement History");
        title.setStyle("-fx-font-size: 24px; -fx-font-weight: bold;");

        Button backButton = new Button("Back to Dashboard");
        backButton.setOnAction(e -> new Dashboard().show(stage));

        HBox header = new HBox(20, backButton, title);
        header.setPadding(new Insets(20));

        TableView<StockMovement> table = new TableView<>();
        table.setItems(movements);

        TableColumn<StockMovement, String> nameColumn =
        new TableColumn<>("Product");

nameColumn.setCellValueFactory(data ->
        new javafx.beans.property.SimpleStringProperty(
                data.getValue().getProductName()));

        TableColumn<StockMovement, String> skuColumn =
                new TableColumn<>("Product SKU");
        skuColumn.setCellValueFactory(data ->
                new javafx.beans.property.SimpleStringProperty(
                        data.getValue().getProductSku()));

        TableColumn<StockMovement, String> typeColumn =
                new TableColumn<>("Movement Type");
        typeColumn.setCellValueFactory(data ->
                new javafx.beans.property.SimpleStringProperty(
                        data.getValue().getMovementType()));

        TableColumn<StockMovement, Number> quantityColumn =
                new TableColumn<>("Quantity");
        quantityColumn.setCellValueFactory(data ->
                new javafx.beans.property.SimpleIntegerProperty(
                        data.getValue().getQuantity()));

        TableColumn<StockMovement, String> dateColumn =
                new TableColumn<>("Date");
        dateColumn.setCellValueFactory(data ->
                new javafx.beans.property.SimpleStringProperty(
                        data.getValue().getMovementDate()));

        table.getColumns().add(nameColumn);
        table.getColumns().add(skuColumn);
        table.getColumns().add(typeColumn);
        table.getColumns().add(quantityColumn);
        table.getColumns().add(dateColumn);

        nameColumn.setPrefWidth(200);
        skuColumn.setPrefWidth(150);
        typeColumn.setPrefWidth(180);
        quantityColumn.setPrefWidth(120);
        dateColumn.setPrefWidth(220);

        try {
            StockHistoryDAO dao = new StockHistoryDAO();
            movements.setAll(dao.getAllMovements());

        } catch (SQLException ex) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Database Error");
            alert.setHeaderText("Could not load stock history.");
            alert.setContentText(ex.getMessage());
            alert.showAndWait();
        }

        VBox content = new VBox(15, table);
        content.setPadding(new Insets(20));

        root.setTop(header);
        root.setCenter(content);

        Scene scene = new Scene(root, 1000, 650);

        stage.setTitle("Inventory Management System - Stock History");
        stage.setScene(scene);
        stage.show();
    }
}
