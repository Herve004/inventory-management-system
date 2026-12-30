package com.inventory.ui;

import com.inventory.database.StockDAO;
import com.inventory.database.ProductDAO;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;

import java.sql.SQLException;

public class ProductsView {

    private final ObservableList<Product> products =
            FXCollections.observableArrayList();

    private final ProductDAO productDAO = new ProductDAO();

    private final TableView<Product> table = new TableView<>();

    public void show(Stage stage) {

        BorderPane root = new BorderPane();
        root.setStyle("-fx-background-color: #F4F6FA;");

        // Header
        Label title = new Label("Product Management");
        title.setStyle("-fx-font-size: 25px; -fx-font-weight: bold;");

        Button backButton = new Button("Back to Dashboard");
        backButton.setOnAction(e -> new Dashboard().show(stage));

        HBox header = new HBox(20, backButton, title);
        header.setPadding(new Insets(25));
        header.setStyle("-fx-background-color: white;");

        // Search and action buttons
        TextField searchField = new TextField();
        searchField.setPromptText("Search products...");

        Button addButton = new Button("+ Add Product");
Button editButton = new Button("Edit");
Button deleteButton = new Button("Delete");

Button stockInButton = new Button("Stock In");
Button stockOutButton = new Button("Stock Out");

        HBox actions = new HBox(
        10, searchField, addButton, editButton,
        deleteButton, stockInButton, stockOutButton
);
actions.setPadding(new Insets(20));

        // Product table
        TableColumn<Product, String> nameCol =
                new TableColumn<>("Product Name");
        nameCol.setCellValueFactory(
                data -> data.getValue().nameProperty());

        TableColumn<Product, String> skuCol =
                new TableColumn<>("SKU");
        skuCol.setCellValueFactory(
                data -> data.getValue().skuProperty());

        TableColumn<Product, String> categoryCol =
                new TableColumn<>("Category");
        categoryCol.setCellValueFactory(
                data -> data.getValue().categoryProperty());

        TableColumn<Product, Number> priceCol =
                new TableColumn<>("Price (RWF)");
        priceCol.setCellValueFactory(
                data -> data.getValue().priceProperty());

        TableColumn<Product, Number> quantityCol =
                new TableColumn<>("Quantity");
        quantityCol.setCellValueFactory(
                data -> data.getValue().quantityProperty());

        table.getColumns().add(nameCol);
        table.getColumns().add(skuCol);
        table.getColumns().add(categoryCol);
        table.getColumns().add(priceCol);
        table.getColumns().add(quantityCol);

        table.setColumnResizePolicy(
                TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN
        );

        // Load saved products from SQLite
        loadProducts();

        table.setItems(products);

        VBox content = new VBox(10, actions, table);
        content.setPadding(new Insets(10, 25, 25, 25));

        root.setTop(header);
        root.setCenter(content);

        // Search
        searchField.textProperty().addListener(
                (obs, oldValue, newValue) -> {

            table.setItems(products.filtered(product ->
                    product.getName().toLowerCase()
                            .contains(newValue.toLowerCase())
                    || product.getSku().toLowerCase()
                            .contains(newValue.toLowerCase())
            ));
        });

        // Add product
        addButton.setOnAction(e -> showProductDialog(null));

        // Edit product
        editButton.setOnAction(e -> {
            Product selected = table.getSelectionModel()
                    .getSelectedItem();

            if (selected == null) {
                showMessage("Select a product to edit.");
            } else {
                showProductDialog(selected);
            }
        });

        // Delete product
        deleteButton.setOnAction(e -> {
            Product selected = table.getSelectionModel()
                    .getSelectedItem();

            if (selected == null) {
                showMessage("Select a product to delete.");
            } else {
                try {
                    productDAO.deleteProduct(selected.getSku());
                    products.remove(selected);
                } catch (SQLException ex) {
                    showError("Could not delete product.", ex);
                }
            }
        });
        // Stock In
stockInButton.setOnAction(e -> {
    Product selected = table.getSelectionModel()
            .getSelectedItem();

    if (selected == null) {
        showMessage("Select a product first.");
    } else {
        showStockDialog(selected, true);
    }
});

// Stock Out
stockOutButton.setOnAction(e -> {
    Product selected = table.getSelectionModel()
            .getSelectedItem();

    if (selected == null) {
        showMessage("Select a product first.");
    } else {
        showStockDialog(selected, false);
    }
});

        Scene scene = new Scene(root, 1100, 700);

        stage.setTitle("Product Management");
        stage.setScene(scene);
        stage.show();
    }

    private void loadProducts() {
        try {
            products.setAll(productDAO.getAllProducts());
        } catch (SQLException ex) {
            showError("Could not load products from database.", ex);
        }
    }

    private void showProductDialog(Product existing) {

        Dialog<ButtonType> dialog = new Dialog<>();

        dialog.setTitle(
                existing == null ? "Add Product" : "Edit Product"
        );

        ButtonType saveButton = new ButtonType(
                "Save", ButtonBar.ButtonData.OK_DONE
        );

        dialog.getDialogPane().getButtonTypes().addAll(
                saveButton, ButtonType.CANCEL
        );

        TextField name = new TextField();
        TextField sku = new TextField();
        TextField category = new TextField();
        TextField price = new TextField();
        TextField quantity = new TextField();

        name.setPromptText("Product name");
        sku.setPromptText("Unique product code");
        category.setPromptText("Category");
        price.setPromptText("Price in RWF");
        quantity.setPromptText("Quantity");

        if (existing != null) {
            name.setText(existing.getName());
            sku.setText(existing.getSku());
            category.setText(existing.getCategory());
            price.setText(String.valueOf(existing.getPrice()));
            quantity.setText(String.valueOf(existing.getQuantity()));
            quantity.setEditable(false);
        }

        GridPane form = new GridPane();
        form.setHgap(10);
        form.setVgap(12);
        form.setPadding(new Insets(20));

        form.addRow(0, new Label("Name:"), name);
        form.addRow(1, new Label("SKU:"), sku);
        form.addRow(2, new Label("Category:"), category);
        form.addRow(3, new Label("Price (RWF):"), price);
        form.addRow(4, new Label(
                existing == null
                        ? "Starting Quantity:"
                        : "Quantity (use Stock In/Out):"),
                quantity);

        dialog.getDialogPane().setContent(form);

        dialog.showAndWait().ifPresent(result -> {

            if (result != saveButton) {
                return;
            }

            try {
                String productName = name.getText().trim();
                String productSku = sku.getText().trim();
                String productCategory = category.getText().trim();

                double productPrice =
                        Double.parseDouble(price.getText());

                int productQuantity = existing == null
                        ? Integer.parseInt(quantity.getText())
                        : existing.getQuantity();

                if (productName.isEmpty()
                        || productSku.isEmpty()
                        || productCategory.isEmpty()
                        || productPrice < 0
                        || productQuantity < 0) {

                    showMessage("Please enter valid product details.");
                    return;
                }

                boolean duplicate = products.stream().anyMatch(p ->
                        p.getSku().equalsIgnoreCase(productSku)
                        && p != existing
                );

                if (duplicate) {
                    showMessage("That SKU already exists.");
                    return;
                }

                Product newProduct = new Product(
                        productName,
                        productSku,
                        productCategory,
                        productPrice,
                        productQuantity
                );

                if (existing == null) {

                    productDAO.addProduct(newProduct);
                    products.add(newProduct);

                } else {

                    String oldSku = existing.getSku();

                    productDAO.updateProduct(oldSku, newProduct);

                    existing.setName(productName);
                    existing.setSku(productSku);
                    existing.setCategory(productCategory);
                    existing.setPrice(productPrice);

                    table.refresh();
                }

            } catch (NumberFormatException ex) {
                showMessage("Enter a valid price and quantity.");

            } catch (SQLException ex) {
                showError("Database operation failed.", ex);
            }
        });
    }

    private void showMessage(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void showError(String message, Exception ex) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Database Error");
        alert.setHeaderText(message);
        alert.setContentText(ex.getMessage());
        alert.showAndWait();

        ex.printStackTrace();
    }

    // Product data model
    public static class Product {

        private final javafx.beans.property.SimpleStringProperty name;
        private final javafx.beans.property.SimpleStringProperty sku;
        private final javafx.beans.property.SimpleStringProperty category;
        private final javafx.beans.property.SimpleDoubleProperty price;
        private final javafx.beans.property.SimpleIntegerProperty quantity;

        public Product(String name, String sku, String category,
                       double price, int quantity) {

            this.name = new javafx.beans.property.SimpleStringProperty(name);
            this.sku = new javafx.beans.property.SimpleStringProperty(sku);
            this.category = new javafx.beans.property.SimpleStringProperty(category);
            this.price = new javafx.beans.property.SimpleDoubleProperty(price);
            this.quantity = new javafx.beans.property.SimpleIntegerProperty(quantity);
        }

        public String getName() { return name.get(); }
        public String getSku() { return sku.get(); }
        public String getCategory() { return category.get(); }
        public double getPrice() { return price.get(); }
        public int getQuantity() { return quantity.get(); }

        public void setName(String value) { name.set(value); }
        public void setSku(String value) { sku.set(value); }
        public void setCategory(String value) { category.set(value); }
        public void setPrice(double value) { price.set(value); }
        public void setQuantity(int value) { quantity.set(value); }

        public javafx.beans.property.StringProperty nameProperty() { return name; }
        public javafx.beans.property.StringProperty skuProperty() { return sku; }
        public javafx.beans.property.StringProperty categoryProperty() { return category; }
        public javafx.beans.property.DoubleProperty priceProperty() { return price; }
        public javafx.beans.property.IntegerProperty quantityProperty() { return quantity; }
    }
private void showStockDialog(Product product, boolean isStockIn) {

    TextInputDialog dialog = new TextInputDialog();
    dialog.setTitle(isStockIn ? "Stock In" : "Stock Out");
    dialog.setHeaderText(
            (isStockIn ? "Add stock to: " : "Remove stock from: ")
                    + product.getName());
    dialog.setContentText("Enter quantity:");

    dialog.showAndWait().ifPresent(input -> {
        try {
            int quantity = Integer.parseInt(input.trim());

            StockDAO stockDAO = new StockDAO();

            if (isStockIn) {
                stockDAO.stockIn(product.getSku(), quantity);
            } else {
                stockDAO.stockOut(product.getSku(), quantity);
            }

            loadProducts();

            showMessage(isStockIn
                    ? "Stock added successfully."
                    : "Stock removed successfully.");

        } catch (NumberFormatException ex) {
            showMessage("Please enter a valid whole number.");
        } catch (IllegalArgumentException | SQLException ex) {
            showMessage(ex.getMessage());
        }
    });
}

}
