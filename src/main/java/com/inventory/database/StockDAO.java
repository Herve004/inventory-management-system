
package com.inventory.database;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class StockDAO {

    public void stockIn(String sku, int quantity) throws SQLException {

        if (quantity <= 0) {
            throw new IllegalArgumentException(
                    "Quantity must be greater than zero.");
        }

        String updateSql = """
                UPDATE products
                SET quantity = quantity + ?
                WHERE sku = ?
                """;

        String historySql = """
                INSERT INTO stock_movements
                (product_sku, movement_type, quantity)
                VALUES (?, 'STOCK IN', ?)
                """;

        try (Connection connection = Database.connect()) {

            connection.setAutoCommit(false);

            try (PreparedStatement update =
                         connection.prepareStatement(updateSql);
                 PreparedStatement history =
                         connection.prepareStatement(historySql)) {

                update.setInt(1, quantity);
                update.setString(2, sku);

                if (update.executeUpdate() == 0) {
                    throw new SQLException("Product not found.");
                }

                history.setString(1, sku);
                history.setInt(2, quantity);
                history.executeUpdate();

                connection.commit();

            } catch (SQLException ex) {
                connection.rollback();
                throw ex;
            }
        }
    }

    public void stockOut(String sku, int quantity) throws SQLException {

        if (quantity <= 0) {
            throw new IllegalArgumentException(
                    "Quantity must be greater than zero.");
        }

        String updateSql = """
                UPDATE products
                SET quantity = quantity - ?
                WHERE sku = ? AND quantity >= ?
                """;

        String historySql = """
                INSERT INTO stock_movements
                (product_sku, movement_type, quantity)
                VALUES (?, 'STOCK OUT', ?)
                """;

        try (Connection connection = Database.connect()) {

            connection.setAutoCommit(false);

            try (PreparedStatement update =
                         connection.prepareStatement(updateSql);
                 PreparedStatement history =
                         connection.prepareStatement(historySql)) {

                update.setInt(1, quantity);
                update.setString(2, sku);
                update.setInt(3, quantity);

                if (update.executeUpdate() == 0) {
                    throw new SQLException(
                            "Product not found or insufficient stock.");
                }

                history.setString(1, sku);
                history.setInt(2, quantity);
                history.executeUpdate();

                connection.commit();

            } catch (SQLException ex) {
                connection.rollback();
                throw ex;
            }
        }
    }
}
