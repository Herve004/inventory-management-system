
package com.inventory.database;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class SalesDAO {

    public void recordSale(String sku, int quantity)
        throws SQLException {
    recordSale(sku, quantity, null);
}

public void recordSale(
        String sku, int quantity, Integer customerId)
        throws SQLException {

        if (quantity <= 0) {
            throw new IllegalArgumentException(
                    "Quantity must be greater than zero.");
        }

        String updateStockSql = """
                UPDATE products
                SET quantity = quantity - ?
                WHERE sku = ? AND quantity >= ?
                """;

        String getPriceSql = """
                SELECT price FROM products WHERE sku = ?
                """;

        String insertSaleSql = """
                INSERT INTO sales
                (product_sku, quantity, unit_price, total_amount, customer_id)
                VALUES (?, ?, ?, ?, ?)
                """;

        String insertMovementSql = """
                INSERT INTO stock_movements
                (product_sku, movement_type, quantity)
                VALUES (?, 'STOCK OUT', ?)
                """;

        try (Connection connection = Database.connect()) {

            connection.setAutoCommit(false);

            try {
                // Check and deduct available stock.
                try (PreparedStatement update =
                             connection.prepareStatement(updateStockSql)) {

                    update.setInt(1, quantity);
                    update.setString(2, sku);
                    update.setInt(3, quantity);

                    if (update.executeUpdate() == 0) {
                        throw new SQLException(
                                "Product not found or insufficient stock.");
                    }
                }

                // Retrieve the product's current selling price.
                double unitPrice;

                try (PreparedStatement priceStatement =
                             connection.prepareStatement(getPriceSql)) {

                    priceStatement.setString(1, sku);

                    try (ResultSet result = priceStatement.executeQuery()) {
                        if (!result.next()) {
                            throw new SQLException("Product not found.");
                        }

                        unitPrice = result.getDouble("price");
                    }
                }

                double totalAmount = unitPrice * quantity;

                // Save the sale.
                try (PreparedStatement sale =
                             connection.prepareStatement(insertSaleSql)) {

                    sale.setString(1, sku);
                    sale.setInt(2, quantity);
                    sale.setDouble(3, unitPrice);
                    sale.setDouble(4, totalAmount);

                    if (customerId != null) {
                        sale.setInt(5, customerId);
                    } else {
                        sale.setNull(5, java.sql.Types.INTEGER);
                    }

                    sale.executeUpdate();
                }

                // Record the corresponding stock movement.
                try (PreparedStatement movement =
                             connection.prepareStatement(insertMovementSql)) {

                    movement.setString(1, sku);
                    movement.setInt(2, quantity);

                    movement.executeUpdate();
                }

                connection.commit();

            } catch (SQLException | RuntimeException ex) {
                connection.rollback();
                throw ex;
            }
        }
    }
    public double getTotalSales() throws SQLException {

    String sql = "SELECT COALESCE(SUM(total_amount), 0) FROM sales";

    try (Connection connection = Database.connect();
         PreparedStatement statement = connection.prepareStatement(sql);
         ResultSet result = statement.executeQuery()) {

        return result.next() ? result.getDouble(1) : 0.0;
    }
}


public static class Sale {

    private final String productName;
    private final String productSku;
    private final int quantity;
    private final double unitPrice;
    private final double totalAmount;
    private final String saleDate;
    private final String customerName;

    public Sale(String productName, String productSku,
                int quantity, double unitPrice,
                double totalAmount, String saleDate,
                String customerName) {

        this.productName = productName;
        this.productSku = productSku;
        this.quantity = quantity;
        this.unitPrice = unitPrice;
        this.totalAmount = totalAmount;
        this.saleDate = saleDate;
        this.customerName = customerName;
    }

    public String getProductName() {
        return productName;
    }

    public String getProductSku() {
        return productSku;
    }

    public int getQuantity() {
        return quantity;
    }

    public double getUnitPrice() {
        return unitPrice;
    }

    public double getTotalAmount() {
        return totalAmount;
    }

    public String getSaleDate() {
        return saleDate;
    }

    public String getCustomerName() {
        return customerName;
    }
}



public List<Sale> getAllSales() throws SQLException {

    List<Sale> sales = new ArrayList<>();

    String sql = """
            SELECT p.name, s.product_sku, s.quantity,
                   s.unit_price, s.total_amount, s.sale_date,
                   COALESCE(c.name, 'Walk-in Customer') AS customer_name
            FROM sales s
            JOIN products p ON s.product_sku = p.sku
            LEFT JOIN customers c ON s.customer_id = c.id
            ORDER BY s.id DESC
            """;

    try (Connection connection = Database.connect();
         PreparedStatement statement = connection.prepareStatement(sql);
         ResultSet result = statement.executeQuery()) {

        while (result.next()) {
            sales.add(new Sale(
                    result.getString("name"),
                    result.getString("product_sku"),
                    result.getInt("quantity"),
                    result.getDouble("unit_price"),
                    result.getDouble("total_amount"),
                    result.getString("sale_date"),
                    result.getString("customer_name")
            ));
        }
    }

    return sales;
}
public int getTotalTransactions() throws SQLException {

    String sql = "SELECT COUNT(*) FROM sales";

    try (Connection connection = Database.connect();
         PreparedStatement statement =
                 connection.prepareStatement(sql);
         ResultSet result = statement.executeQuery()) {

        return result.next() ? result.getInt(1) : 0;
    }
}

public int getTotalUnitsSold() throws SQLException {

    String sql = "SELECT COALESCE(SUM(quantity), 0) FROM sales";

    try (Connection connection = Database.connect();
         PreparedStatement statement =
                 connection.prepareStatement(sql);
         ResultSet result = statement.executeQuery()) {

        return result.next() ? result.getInt(1) : 0;
    }
}

public double getAverageSaleValue() throws SQLException {

    String sql = "SELECT COALESCE(AVG(total_amount), 0) FROM sales";

    try (Connection connection = Database.connect();
         PreparedStatement statement =
                 connection.prepareStatement(sql);
         ResultSet result = statement.executeQuery()) {

        return result.next() ? result.getDouble(1) : 0.0;
    }
}

}
