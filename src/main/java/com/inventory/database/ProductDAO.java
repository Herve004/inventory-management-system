
package com.inventory.database;

import com.inventory.ui.ProductsView.Product;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ProductDAO {

    public List<Product> getAllProducts() throws SQLException {

        List<Product> products = new ArrayList<>();

        String sql = "SELECT name, sku, category, price, quantity FROM products";

        try (Connection connection = Database.connect();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {

            while (result.next()) {
                products.add(new Product(
                        result.getString("name"),
                        result.getString("sku"),
                        result.getString("category"),
                        result.getDouble("price"),
                        result.getInt("quantity")
                ));
            }
        }

        return products;
    }

    public void addProduct(Product product) throws SQLException {

        String sql = """
                INSERT INTO products (name, sku, category, price, quantity)
                VALUES (?, ?, ?, ?, ?)
                """;

        try (Connection connection = Database.connect();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, product.getName());
            statement.setString(2, product.getSku());
            statement.setString(3, product.getCategory());
            statement.setDouble(4, product.getPrice());
            statement.setInt(5, product.getQuantity());

            statement.executeUpdate();
        }
    }

    public void updateProduct(String oldSku, Product product)
        throws SQLException {

    String checkSql = """
            SELECT
                EXISTS (
                    SELECT 1 FROM sales
                    WHERE product_sku = ?
                )
                OR EXISTS (
                    SELECT 1 FROM stock_movements
                    WHERE product_sku = ?
                )
            """;

    String updateSql = """
            UPDATE products
            SET name = ?, sku = ?, category = ?, price = ?
            WHERE sku = ?
            """;

    try (Connection connection = Database.connect()) {

        if (!oldSku.equals(product.getSku())) {

            try (PreparedStatement check =
                    connection.prepareStatement(checkSql)) {

                check.setString(1, oldSku);
                check.setString(2, oldSku);

                try (ResultSet result = check.executeQuery()) {
                    if (result.next() && result.getBoolean(1)) {
                        throw new SQLException(
                                "SKU cannot be changed because this product "
                                + "has transaction history."
                        );
                    }
                }
            }
        }

        try (PreparedStatement statement =
                connection.prepareStatement(updateSql)) {

            statement.setString(1, product.getName());
            statement.setString(2, product.getSku());
            statement.setString(3, product.getCategory());
            statement.setDouble(4, product.getPrice());
            statement.setString(5, oldSku);

            statement.executeUpdate();
        }
    }
}

    public void deleteProduct(String sku) throws SQLException {

    String sql = """
            DELETE FROM products
            WHERE sku = ?
            AND NOT EXISTS (
                SELECT 1 FROM sales
                WHERE product_sku = ?
            )
            AND NOT EXISTS (
                SELECT 1 FROM stock_movements
                WHERE product_sku = ?
            )
            """;

    try (Connection connection = Database.connect();
         PreparedStatement statement =
                 connection.prepareStatement(sql)) {

        statement.setString(1, sku);
        statement.setString(2, sku);
        statement.setString(3, sku);

        int rowsDeleted = statement.executeUpdate();

        if (rowsDeleted == 0) {
            throw new SQLException(
                    "Product cannot be deleted because it has sales "
                    + "or stock movement history, or it does not exist."
            );
        }
    }
}
public int getTotalProducts() throws SQLException {

    String sql = "SELECT COUNT(*) FROM products";

    try (Connection connection = Database.connect();
         PreparedStatement statement =
                 connection.prepareStatement(sql);
         ResultSet result = statement.executeQuery()) {

        return result.next() ? result.getInt(1) : 0;
    }
}

public double getTotalStockValue() throws SQLException {

    String sql = """
            SELECT COALESCE(SUM(price * quantity), 0)
            FROM products
            """;

    try (Connection connection = Database.connect();
         PreparedStatement statement =
                 connection.prepareStatement(sql);
         ResultSet result = statement.executeQuery()) {

        return result.next() ? result.getDouble(1) : 0.0;
    }
}

public int getLowStockCount() throws SQLException {

    String sql = "SELECT COUNT(*) FROM products WHERE quantity <= 5";

    try (Connection connection = Database.connect();
         PreparedStatement statement = connection.prepareStatement(sql);
         ResultSet result = statement.executeQuery()) {

        return result.getInt(1);
    }
}
public int getTotalStockUnits() throws SQLException {

    String sql = """
            SELECT COALESCE(SUM(quantity), 0)
            FROM products
            """;

    try (Connection connection = Database.connect();
         PreparedStatement statement =
                 connection.prepareStatement(sql);
         ResultSet result = statement.executeQuery()) {

        return result.next() ? result.getInt(1) : 0;
    }
}
public List<Product> getLowStockProducts() throws SQLException {

    List<Product> products = new ArrayList<>();

    String sql = """
            SELECT name, sku, category, price, quantity
            FROM products
            WHERE quantity <= 5
            ORDER BY quantity ASC
            """;

    try (Connection connection = Database.connect();
         PreparedStatement statement =
                 connection.prepareStatement(sql);
         ResultSet result = statement.executeQuery()) {

        while (result.next()) {
            products.add(new Product(
                    result.getString("name"),
                    result.getString("sku"),
                    result.getString("category"),
                    result.getDouble("price"),
                    result.getInt("quantity")
            ));
        }
    }

    return products;
}
}
