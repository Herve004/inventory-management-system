
package com.inventory.ui;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;
import javafx.scene.layout.HBox;
import javafx.scene.layout.GridPane;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;
import com.inventory.database.ProductDAO;
import javafx.scene.control.Alert;
import java.sql.SQLException;
import com.inventory.database.SalesDAO;

public class Dashboard {

    public void show(Stage stage) {

        BorderPane root = new BorderPane();
        root.setStyle("-fx-background-color: #F4F6FA;");

        // LEFT SIDEBAR
        VBox sidebar = new VBox(20);
        sidebar.setPadding(new Insets(30, 20, 30, 20));
        sidebar.setPrefWidth(220);
        sidebar.setStyle("-fx-background-color: #172033;");

        Label appName = new Label("INVENTORY");
        appName.setFont(Font.font("Arial", FontWeight.BOLD, 22));
        appName.setTextFill(Color.WHITE);

        Button dashboardBtn = createNavButton("Dashboard");
        Button productsBtn = createNavButton("Products");
        Button salesBtn = createNavButton("Sales");
        Button customersBtn = createNavButton("Customers");
        Button reportsBtn = createNavButton("Reports");
        Button historyBtn = createNavButton("Stock History");

        historyBtn.setOnAction(e ->
        new StockHistoryView().show(stage));

        productsBtn.setOnAction(e -> new ProductsView().show(stage));

        salesBtn.setOnAction(e ->
        new SalesView().show(stage));

        customersBtn.setOnAction(e ->
        new CustomersView().show(stage));

        reportsBtn.setOnAction(e ->
        new ReportsView().show(stage));

        sidebar.getChildren().addAll(
                appName,
                dashboardBtn,
                productsBtn,
                salesBtn,
                customersBtn,
                reportsBtn,
                historyBtn
        );

        // TOP HEADER
        HBox header = new HBox();
        header.setPadding(new Insets(20, 30, 20, 30));
        header.setAlignment(Pos.CENTER_LEFT);
        header.setStyle("-fx-background-color: white;");

        Label title = new Label("Dashboard");
        title.setFont(Font.font("Arial", FontWeight.BOLD, 26));

        header.getChildren().add(title);

        // DASHBOARD CONTENT
        VBox content = new VBox(25);
        content.setPadding(new Insets(30));

        Label overview = new Label("Business Overview");
        overview.setFont(Font.font("Arial", FontWeight.BOLD, 20));

        GridPane cards = new GridPane();
cards.setHgap(20);
cards.setVgap(20);

try {
    ProductDAO dao = new ProductDAO();

    int totalProducts = dao.getTotalProducts();
    double stockValue = dao.getTotalStockValue();
    int lowStock = dao.getLowStockCount();

    SalesDAO salesDao = new SalesDAO();
double totalSales = salesDao.getTotalSales();

    cards.add(createCard(
        "Total Products",
        String.valueOf(totalProducts)), 0, 0);

    cards.add(createCard(
        "Stock Value",
        String.format("%,.0f RWF", stockValue)), 1, 0);

    cards.add(createCard(
        "Total Sales",
        String.format("%,.0f RWF", totalSales)), 0, 1);

    cards.add(createCard(
        "Low Stock Items",
        String.valueOf(lowStock)), 1, 1);

} catch (SQLException ex) {
    Alert alert = new Alert(Alert.AlertType.ERROR);
    alert.setTitle("Database Error");
    alert.setHeaderText("Could not load dashboard statistics.");
    alert.setContentText(ex.getMessage());
    alert.showAndWait();
}

        Label welcome = new Label("Welcome to your Inventory Management System.");
        welcome.setFont(Font.font("Arial", 14));

        content.getChildren().addAll(overview, cards, welcome);

        root.setLeft(sidebar);
        root.setTop(header);
        root.setCenter(content);

        Scene scene = new Scene(root, 1100, 700);

        stage.setTitle("Inventory Management System");
        stage.setScene(scene);
        stage.setMinWidth(900);
        stage.setMinHeight(600);
        stage.show();
    }

    private Button createNavButton(String text) {
        Button button = new Button(text);
        button.setMaxWidth(Double.MAX_VALUE);
        button.setAlignment(Pos.CENTER_LEFT);
        button.setStyle(
                "-fx-background-color: transparent;" +
                "-fx-text-fill: white;" +
                "-fx-font-size: 14px;" +
                "-fx-padding: 12 10;"
        );
        return button;
    }

    private VBox createCard(String title, String value) {
        VBox card = new VBox(12);
        card.setPadding(new Insets(22));
        card.setPrefSize(300, 120);
        card.setStyle(
                "-fx-background-color: white;" +
                "-fx-background-radius: 12;" +
                "-fx-border-color: #E5E7EB;" +
                "-fx-border-radius: 12;"
        );

        Label cardTitle = new Label(title);
        cardTitle.setTextFill(Color.GRAY);
        cardTitle.setFont(Font.font("Arial", 14));

        Label cardValue = new Label(value);
        cardValue.setFont(Font.font("Arial", FontWeight.BOLD, 24));
        cardValue.setTextFill(Color.web("#172033"));

        card.getChildren().addAll(cardTitle, cardValue);

        return card;
    }
}
