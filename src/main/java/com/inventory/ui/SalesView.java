
package com.inventory.ui;

import com.inventory.database.ProductDAO;
import com.inventory.database.SalesDAO;
import com.inventory.database.CustomerDAO;
import com.inventory.database.CustomerDAO.Customer;
import com.inventory.ui.ProductsView.Product;
import com.inventory.database.SalesDAO.Sale;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.util.StringConverter;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.SimpleIntegerProperty;

import java.sql.SQLException;

public class SalesView {

    private final ObservableList<Sale> sales =
        FXCollections.observableArrayList();

private TableView<Sale> salesTable;

    private final ObservableList<Product> products =
            FXCollections.observableArrayList();

    private final ObservableList<Customer> customers =
            FXCollections.observableArrayList();

    private ComboBox<Customer> customerCombo;
    private ComboBox<Product> productCombo;
    private TextField quantityField;
    private Label totalLabel;

    public void show(Stage stage) {

        BorderPane root = new BorderPane();
        root.setStyle("-fx-background-color: #F4F6FA;");

        Label title = new Label("Sales Management");
        title.setStyle(
                "-fx-font-size: 24px; -fx-font-weight: bold;");

        Button backButton = new Button("Back to Dashboard");
        backButton.setOnAction(e -> new Dashboard().show(stage));

        VBox header = new VBox(15, backButton, title);
        header.setPadding(new Insets(25));

        GridPane form = new GridPane();
        form.setHgap(15);
        form.setVgap(20);
        form.setPadding(new Insets(30));

        customerCombo = new ComboBox<>(customers);
        customerCombo.setPromptText("Walk-in Customer");
        customerCombo.setPrefWidth(250);
        customerCombo.setConverter(new StringConverter<>() {
            @Override
            public String toString(Customer customer) {
                return customer == null ? "" : customer.getName();
            }

            @Override
            public Customer fromString(String string) {
                return null;
            }
        });

        productCombo = new ComboBox<>(products);
        productCombo.setPromptText("Select a product");
        productCombo.setPrefWidth(250);

        productCombo.setConverter(new StringConverter<>() {
            @Override
            public String toString(Product product) {
                return product == null
                        ? ""
                        : product.getName() + " (" + product.getSku() + ")";
            }

            @Override
            public Product fromString(String string) {
                return null;
            }
        });

        form.add(new Label("Customer (optional):"), 0, 0);
        form.add(customerCombo, 1, 0);

        quantityField = new TextField();
        quantityField.setPromptText("Enter quantity");
        quantityField.setPrefWidth(250);

        totalLabel = new Label("0 RWF");
        totalLabel.setStyle(
                "-fx-font-size: 20px; -fx-font-weight: bold;");

        Button recordSaleButton = new Button("Record Sale");

        form.add(new Label("Select Product:"), 0, 1);
        form.add(productCombo, 1, 1);

        form.add(new Label("Quantity:"), 0, 2);
        form.add(quantityField, 1, 2);

        form.add(new Label("Total Amount:"), 0, 3);
        form.add(totalLabel, 1, 3);

        form.add(recordSaleButton, 1, 4);

        productCombo.valueProperty().addListener(
                (obs, oldValue, newValue) -> updateTotal());

        quantityField.textProperty().addListener(
                (obs, oldValue, newValue) -> updateTotal());

        recordSaleButton.setOnAction(e -> recordSale());

        Label historyTitle = new Label("Sales History");
historyTitle.setStyle(
        "-fx-font-size: 20px; -fx-font-weight: bold;");

VBox content = new VBox(
        20,
        form,
        historyTitle,
        createSalesTable()
);
        content.setPadding(new Insets(20));

        root.setTop(header);
        root.setCenter(content);

        Scene scene = new Scene(root, 1000, 650);

        stage.setTitle("Inventory Management System - Sales");
        stage.setScene(scene);
        stage.show();

        loadCustomers();
        loadProducts();
        loadSales();
    }

    private void loadCustomers() {

        try {
            CustomerDAO dao = new CustomerDAO();
            customers.setAll(dao.getAllCustomers());

        } catch (SQLException ex) {
            showMessage("Could not load customers: " + ex.getMessage());
        }
    }

    private void loadProducts() {

        try {
            ProductDAO dao = new ProductDAO();
            products.setAll(dao.getAllProducts());

        } catch (SQLException ex) {
            showMessage("Could not load products: " + ex.getMessage());
        }
    }

    
    private void updateTotal() {

        Product selected = productCombo.getValue();

        try {
            int quantity = Integer.parseInt(quantityField.getText().trim());

            if (selected != null && quantity > 0) {
                double total = selected.getPrice() * quantity;
                totalLabel.setText(String.format("%,.0f RWF", total));
                return;
            }

        } catch (NumberFormatException ignored) {
            // Wait for a valid quantity.
        }

        totalLabel.setText("0 RWF");
    }

    private void recordSale() {

        Product selected = productCombo.getValue();

        if (selected == null) {
            showMessage("Please select a product.");
            return;
        }

        int quantity;

        try {
            quantity = Integer.parseInt(quantityField.getText().trim());

            if (quantity <= 0) {
                showMessage("Quantity must be greater than zero.");
                return;
            }

        } catch (NumberFormatException ex) {
            showMessage("Enter a valid whole number.");
            return;
        }

        if (quantity > selected.getQuantity()) {
            showMessage("Insufficient stock. Available: "
                    + selected.getQuantity());
            return;
        }

        try {
            SalesDAO dao = new SalesDAO();
            Customer selectedCustomer = customerCombo.getValue();
            Integer customerId = selectedCustomer == null
                    ? null
                    : selectedCustomer.getId();
            dao.recordSale(selected.getSku(), quantity, customerId);

            showMessage("Sale recorded successfully!");

            customerCombo.setValue(null);
            quantityField.clear();
            productCombo.setValue(null);
            totalLabel.setText("0 RWF");

            loadProducts();
            loadSales();

        } catch (SQLException ex) {
            showMessage("Could not record sale: " + ex.getMessage());
        }
    }

    private void showMessage(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }


private TableView<Sale> createSalesTable() {

    salesTable = new TableView<>();
    salesTable.setItems(sales);

    TableColumn<Sale, String> customerColumn =
            new TableColumn<>("Customer");

    customerColumn.setCellValueFactory(data ->
            new SimpleStringProperty(
                    data.getValue().getCustomerName()));

    TableColumn<Sale, String> nameColumn =
            new TableColumn<>("Product");

    nameColumn.setCellValueFactory(data ->
            new SimpleStringProperty(
                    data.getValue().getProductName()));

    TableColumn<Sale, String> skuColumn =
            new TableColumn<>("SKU");

    skuColumn.setCellValueFactory(data ->
            new SimpleStringProperty(
                    data.getValue().getProductSku()));

    TableColumn<Sale, Number> quantityColumn =
            new TableColumn<>("Quantity");

    quantityColumn.setCellValueFactory(data ->
            new SimpleIntegerProperty(
                    data.getValue().getQuantity()));

    TableColumn<Sale, String> priceColumn =
            new TableColumn<>("Unit Price");

    priceColumn.setCellValueFactory(data ->
            new SimpleStringProperty(
                    String.format("%,.0f RWF",
                            data.getValue().getUnitPrice())));

    TableColumn<Sale, String> totalColumn =
            new TableColumn<>("Total");

    totalColumn.setCellValueFactory(data ->
            new SimpleStringProperty(
                    String.format("%,.0f RWF",
                            data.getValue().getTotalAmount())));

    TableColumn<Sale, String> dateColumn =
            new TableColumn<>("Date");

    dateColumn.setCellValueFactory(data ->
            new SimpleStringProperty(
                    data.getValue().getSaleDate()));

    salesTable.getColumns().add(customerColumn);
    salesTable.getColumns().add(nameColumn);
    salesTable.getColumns().add(skuColumn);
    salesTable.getColumns().add(quantityColumn);
    salesTable.getColumns().add(priceColumn);
    salesTable.getColumns().add(totalColumn);
    salesTable.getColumns().add(dateColumn);

    return salesTable;
}


private void loadSales() {

    try {
        SalesDAO dao = new SalesDAO();
        sales.setAll(dao.getAllSales());

    } catch (SQLException ex) {
        showMessage("Could not load sales history: "
                + ex.getMessage());
    }
}

}
