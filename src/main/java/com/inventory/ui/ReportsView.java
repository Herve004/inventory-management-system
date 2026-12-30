package com.inventory.ui;

import com.inventory.database.SalesDAO;
import com.inventory.database.StockHistoryDAO;
import com.inventory.database.ProductDAO;

import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import javafx.scene.control.cell.PropertyValueFactory;

import java.sql.SQLException;
import java.time.LocalDate;
import java.io.FileWriter;
import java.io.IOException;

public class ReportsView {

    public void show(Stage stage) {

        BorderPane root = new BorderPane();
        root.setPadding(new Insets(25));

        Label title = new Label("Reports & Analytics");
        title.setStyle(
                "-fx-font-size: 26px; -fx-font-weight: bold;");

        Button backButton = new Button("Back to Dashboard");
        backButton.setOnAction(e ->
                new Dashboard().show(stage));

        VBox header = new VBox(15, backButton, title);
        root.setTop(header);

        GridPane cards = new GridPane();
cards.setHgap(20);
cards.setVgap(20);
cards.setPadding(new Insets(25, 0, 0, 0));

try {
    SalesDAO salesDAO = new SalesDAO();

    double revenue = salesDAO.getTotalSales();
    int transactions = salesDAO.getTotalTransactions();
    int unitsSold = salesDAO.getTotalUnitsSold();
    double averageSale = salesDAO.getAverageSaleValue();

    cards.add(createReportCard(
            "Total Revenue",
            String.format("%,.0f RWF", revenue)), 0, 0);

    cards.add(createReportCard(
            "Total Transactions",
            String.valueOf(transactions)), 1, 0);

    cards.add(createReportCard(
            "Units Sold",
            String.valueOf(unitsSold)), 0, 1);

    cards.add(createReportCard(
            "Average Sale Value",
            String.format("%,.0f RWF", averageSale)), 1, 1);

} catch (Exception e) {
    Label error = new Label(
            "Could not load sales reports: " + e.getMessage());
    cards.add(error, 0, 0);
}

GridPane inventoryCards = new GridPane();
inventoryCards.setHgap(20);
inventoryCards.setVgap(20);

try {
    ProductDAO productDAO = new ProductDAO();

    int totalProducts = productDAO.getTotalProducts();
    int totalStockUnits = productDAO.getTotalStockUnits();
    double stockValue = productDAO.getTotalStockValue();
    int lowStock = productDAO.getLowStockCount();

    inventoryCards.add(createReportCard(
            "Registered Products",
            String.valueOf(totalProducts)), 0, 0);

    inventoryCards.add(createReportCard(
            "Total Stock Units",
            String.valueOf(totalStockUnits)), 1, 0);

    inventoryCards.add(createReportCard(
            "Inventory Value",
            String.format("%,.0f RWF", stockValue)), 0, 1);

    inventoryCards.add(createReportCard(
            "Low-Stock Products",
            String.valueOf(lowStock)), 1, 1);

} catch (Exception e) {
    inventoryCards.add(
            new Label("Could not load inventory reports: "
                    + e.getMessage()), 0, 0);
}
// Low Stock Products Table
Label lowStockHeading = new Label("Low Stock Products");
lowStockHeading.setStyle(
        "-fx-font-size: 20px; -fx-font-weight: bold;");

TableView<ProductsView.Product> lowStockTable =
        new TableView<>();

TableColumn<ProductsView.Product, String> nameColumn =
        new TableColumn<>("Product Name");
nameColumn.setCellValueFactory(
        new PropertyValueFactory<>("name"));

TableColumn<ProductsView.Product, String> skuColumn =
        new TableColumn<>("SKU");
skuColumn.setCellValueFactory(
        new PropertyValueFactory<>("sku"));

TableColumn<ProductsView.Product, String> categoryColumn =
        new TableColumn<>("Category");
categoryColumn.setCellValueFactory(
        new PropertyValueFactory<>("category"));

TableColumn<ProductsView.Product, Double> priceColumn =
        new TableColumn<>("Price");
priceColumn.setCellValueFactory(
        new PropertyValueFactory<>("price"));

TableColumn<ProductsView.Product, Integer> quantityColumn =
        new TableColumn<>("Quantity Remaining");
quantityColumn.setCellValueFactory(
        new PropertyValueFactory<>("quantity"));

lowStockTable.getColumns().add(nameColumn);
lowStockTable.getColumns().add(skuColumn);
lowStockTable.getColumns().add(categoryColumn);
lowStockTable.getColumns().add(priceColumn);
lowStockTable.getColumns().add(quantityColumn);

lowStockTable.setColumnResizePolicy(
        TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);

lowStockTable.setPlaceholder(
        new Label("No low-stock products."));

try {
    ProductDAO productDAO = new ProductDAO();

    lowStockTable.setItems(
            javafx.collections.FXCollections.observableArrayList(
                    productDAO.getLowStockProducts()
            )
    );

} catch (Exception e) {
    e.printStackTrace();
}
DatePicker startDatePicker = new DatePicker();
startDatePicker.setPromptText("Start date");

DatePicker endDatePicker = new DatePicker();
endDatePicker.setPromptText("End date");

Button filterButton = new Button("Filter");
Button resetButton = new Button("Reset");
Button exportButton = new Button("Export Sales CSV");
TableView<SalesDAO.Sale> salesTable = new TableView<>();

exportButton.setOnAction(e -> {
    javafx.stage.FileChooser fileChooser =
            new javafx.stage.FileChooser();

    fileChooser.setTitle("Export Sales History");
    fileChooser.setInitialFileName("sales-report.csv");

    fileChooser.getExtensionFilters().add(
            new javafx.stage.FileChooser.ExtensionFilter(
                    "CSV Files", "*.csv"));

    java.io.File file = fileChooser.showSaveDialog(stage);

    if (file == null) return;

    try (FileWriter writer = new FileWriter(file)) {

        writer.write(
                "Customer,Product,SKU,Quantity,Unit Price,Total Amount,Date\n");

        for (SalesDAO.Sale sale : salesTable.getItems()) {
            writer.write(String.format(
                    "\"%s\",\"%s\",\"%s\",%d,%.2f,%.2f,\"%s\"%n",
                    sale.getCustomerName(),
                    sale.getProductName(),
                    sale.getProductSku(),
                    sale.getQuantity(),
                    sale.getUnitPrice(),
                    sale.getTotalAmount(),
                    sale.getSaleDate()
            ));
        }

        new Alert(
                Alert.AlertType.INFORMATION,
                "Sales report exported successfully."
        ).showAndWait();

    } catch (IOException ex) {
        new Alert(
                Alert.AlertType.ERROR,
                "Could not export sales report: " + ex.getMessage()
        ).showAndWait();
    }
});

HBox dateFilters = new HBox(
        10,
        startDatePicker,
        endDatePicker,
        filterButton,
        resetButton,
        exportButton
);
Label salesHistoryHeading = new Label("Sales History");
salesHistoryHeading.setStyle(
        "-fx-font-size: 20px; -fx-font-weight: bold;");
TableColumn<SalesDAO.Sale, String> customerColumn =
        new TableColumn<>("Customer");
customerColumn.setCellValueFactory(
        new PropertyValueFactory<>("customerName"));

TableColumn<SalesDAO.Sale, String> productColumn =
        new TableColumn<>("Product");
productColumn.setCellValueFactory(
        new PropertyValueFactory<>("productName"));

TableColumn<SalesDAO.Sale, String> saleSkuColumn =
        new TableColumn<>("SKU");
saleSkuColumn.setCellValueFactory(
        new PropertyValueFactory<>("productSku"));

TableColumn<SalesDAO.Sale, Integer> saleQuantityColumn =
        new TableColumn<>("Quantity");
saleQuantityColumn.setCellValueFactory(
        new PropertyValueFactory<>("quantity"));

TableColumn<SalesDAO.Sale, Double> unitPriceColumn =
        new TableColumn<>("Unit Price");
unitPriceColumn.setCellValueFactory(
        new PropertyValueFactory<>("unitPrice"));

TableColumn<SalesDAO.Sale, Double> totalColumn =
        new TableColumn<>("Total Amount");
totalColumn.setCellValueFactory(
        new PropertyValueFactory<>("totalAmount"));

TableColumn<SalesDAO.Sale, String> dateColumn =
        new TableColumn<>("Date");
dateColumn.setCellValueFactory(
        new PropertyValueFactory<>("saleDate"));

salesTable.getColumns().add(customerColumn);
salesTable.getColumns().add(productColumn);
salesTable.getColumns().add(saleSkuColumn);
salesTable.getColumns().add(saleQuantityColumn);
salesTable.getColumns().add(unitPriceColumn);
salesTable.getColumns().add(totalColumn);
salesTable.getColumns().add(dateColumn);

salesTable.setColumnResizePolicy(
        TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);

salesTable.setPlaceholder(
        new Label("No sales recorded yet."));

java.util.List<SalesDAO.Sale> loadedSales;
try {
    loadedSales = new SalesDAO().getAllSales();
} catch (SQLException e) {
    Alert alert = new Alert(Alert.AlertType.ERROR);
    alert.setTitle("Database Error");
    alert.setHeaderText("Could not load sales history.");
    alert.setContentText(e.getMessage());
    alert.showAndWait();
    loadedSales = java.util.List.of();
}
final java.util.List<SalesDAO.Sale> allSales = loadedSales;

salesTable.setItems(
        javafx.collections.FXCollections.observableArrayList(allSales)
);

filterButton.setOnAction(e -> {
    LocalDate start = startDatePicker.getValue();
    LocalDate end = endDatePicker.getValue();

    if (start != null && end != null && end.isBefore(start)) {
        new Alert(
                Alert.AlertType.WARNING,
                "End date cannot be before start date."
        ).showAndWait();
        return;
    }

    var filteredSales = allSales.stream()
            .filter(sale -> {
                LocalDate saleDate = LocalDate.parse(
                        sale.getSaleDate().substring(0, 10)
                );

                boolean afterStart =
                        start == null || !saleDate.isBefore(start);

                boolean beforeEnd =
                        end == null || !saleDate.isAfter(end);

                return afterStart && beforeEnd;
            })
            .toList();

    salesTable.setItems(
            javafx.collections.FXCollections.observableArrayList(
                    filteredSales
            )
    );
});

resetButton.setOnAction(e -> {
    startDatePicker.setValue(null);
    endDatePicker.setValue(null);

    salesTable.setItems(
            javafx.collections.FXCollections.observableArrayList(allSales)
    );
});
Label stockMovementHeading = new Label("Stock Movement History");
stockMovementHeading.setStyle(
        "-fx-font-size: 20px; -fx-font-weight: bold;");

TableView<StockHistoryDAO.StockMovement> movementTable =
        new TableView<>();

TableColumn<StockHistoryDAO.StockMovement, String> movementProduct =
        new TableColumn<>("Product");
movementProduct.setCellValueFactory(
        new PropertyValueFactory<>("productName"));

TableColumn<StockHistoryDAO.StockMovement, String> movementSku =
        new TableColumn<>("SKU");
movementSku.setCellValueFactory(
        new PropertyValueFactory<>("productSku"));

TableColumn<StockHistoryDAO.StockMovement, String> movementType =
        new TableColumn<>("Movement Type");
movementType.setCellValueFactory(
        new PropertyValueFactory<>("movementType"));

TableColumn<StockHistoryDAO.StockMovement, Integer> movementQuantity =
        new TableColumn<>("Quantity");
movementQuantity.setCellValueFactory(
        new PropertyValueFactory<>("quantity"));

TableColumn<StockHistoryDAO.StockMovement, String> movementDate =
        new TableColumn<>("Date");
movementDate.setCellValueFactory(
        new PropertyValueFactory<>("movementDate"));

movementTable.getColumns().add(movementProduct);
movementTable.getColumns().add(movementSku);
movementTable.getColumns().add(movementType);
movementTable.getColumns().add(movementQuantity);
movementTable.getColumns().add(movementDate);

movementTable.setColumnResizePolicy(
        TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);

movementTable.setPlaceholder(
        new Label("No stock movements recorded yet."));

try {
    StockHistoryDAO stockHistoryDAO = new StockHistoryDAO();

    movementTable.setItems(
            javafx.collections.FXCollections.observableArrayList(
                    stockHistoryDAO.getAllMovements()
            )
    );

} catch (Exception e) {
    e.printStackTrace();
}
Button exportStockMovementsButton =
        new Button("Export Stock Movements CSV");

exportStockMovementsButton.setOnAction(e -> {
    javafx.stage.FileChooser fileChooser =
            new javafx.stage.FileChooser();

    fileChooser.setTitle("Export Stock Movement History");
    fileChooser.setInitialFileName("stock-movements.csv");
    fileChooser.getExtensionFilters().add(
            new javafx.stage.FileChooser.ExtensionFilter(
                    "CSV Files", "*.csv"));

    java.io.File file = fileChooser.showSaveDialog(stage);
    if (file == null) return;

    try (FileWriter writer = new FileWriter(file)) {
        writer.write("Product,SKU,Movement Type,Quantity,Date\n");

        for (StockHistoryDAO.StockMovement movement :
                movementTable.getItems()) {
            writer.write(String.join(",",
                    csvField(movement.getProductName()),
                    csvField(movement.getProductSku()),
                    csvField(movement.getMovementType()),
                    Integer.toString(movement.getQuantity()),
                    csvField(movement.getMovementDate())
            ) + System.lineSeparator());
        }

        new Alert(
                Alert.AlertType.INFORMATION,
                "Stock movement history exported successfully."
        ).showAndWait();
    } catch (IOException ex) {
        new Alert(
                Alert.AlertType.ERROR,
                "Could not export stock movement history: "
                        + ex.getMessage()
        ).showAndWait();
    }
});
Label salesHeading = new Label("Sales Overview");
salesHeading.setStyle(
        "-fx-font-size: 20px; -fx-font-weight: bold;");

Label inventoryHeading = new Label("Inventory Overview");
inventoryHeading.setStyle(
        "-fx-font-size: 20px; -fx-font-weight: bold;");

VBox reportContent = new VBox(
        25,
        salesHeading,
        cards,
        inventoryHeading,
        inventoryCards,
        lowStockHeading,
        lowStockTable,
        salesHistoryHeading,
        dateFilters,
        salesTable,
        stockMovementHeading,
        movementTable,
        exportStockMovementsButton
);

reportContent.setPadding(new Insets(25));
reportContent.setSpacing(15);

ScrollPane scrollPane = new ScrollPane(reportContent);
scrollPane.setFitToWidth(true);

root.setCenter(scrollPane);

        Scene scene = new Scene(root, 1100, 700);

        stage.setTitle("Inventory Management - Reports");
        stage.setScene(scene);
        stage.show();
    }

    private String csvField(String value) {
        return "\"" + value.replace("\"", "\"\"") + "\"";
    }

    private VBox createReportCard(String heading, String value) {

    Label headingLabel = new Label(heading);
    headingLabel.setStyle(
            "-fx-font-size: 14px; -fx-text-fill: #666666;");

    Label valueLabel = new Label(value);
    valueLabel.setStyle(
            "-fx-font-size: 24px; -fx-font-weight: bold;");

    VBox card = new VBox(12, headingLabel, valueLabel);
    card.setPadding(new Insets(25));
    card.setPrefSize(300, 130);
    card.setStyle(
            "-fx-background-color: white;"
            + "-fx-background-radius: 10;"
            + "-fx-border-color: #E0E0E0;"
            + "-fx-border-radius: 10;");

    return card;
}
}