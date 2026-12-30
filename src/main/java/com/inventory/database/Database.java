
package com.inventory.database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class Database {

    private static final String URL = "jdbc:sqlite:inventory.db";

    public static Connection connect() throws SQLException {
        return DriverManager.getConnection(URL);
    }

    
public static void initialize() {

    String productsSql = """
            CREATE TABLE IF NOT EXISTS products (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                name TEXT NOT NULL,
                sku TEXT NOT NULL UNIQUE,
                category TEXT NOT NULL,
                price REAL NOT NULL CHECK(price >= 0),
                quantity INTEGER NOT NULL CHECK(quantity >= 0),
                created_at DATETIME DEFAULT CURRENT_TIMESTAMP
            );
            """;

    String movementsSql = """
            CREATE TABLE IF NOT EXISTS stock_movements (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                product_sku TEXT NOT NULL,
                movement_type TEXT NOT NULL,
                quantity INTEGER NOT NULL CHECK(quantity > 0),
                movement_date DATETIME DEFAULT CURRENT_TIMESTAMP,
                FOREIGN KEY (product_sku)
                    REFERENCES products(sku)
                    ON DELETE CASCADE
            );
            """;

String customersSql = """
        CREATE TABLE IF NOT EXISTS customers (
            id INTEGER PRIMARY KEY AUTOINCREMENT,
            name TEXT NOT NULL,
            phone TEXT,
            email TEXT,
            created_at DATETIME DEFAULT CURRENT_TIMESTAMP
        );
        """;

String salesSql = """
        CREATE TABLE IF NOT EXISTS sales (
            id INTEGER PRIMARY KEY AUTOINCREMENT,
            product_sku TEXT NOT NULL,
            quantity INTEGER NOT NULL CHECK(quantity > 0),
            unit_price REAL NOT NULL CHECK(unit_price >= 0),
            total_amount REAL NOT NULL CHECK(total_amount >= 0),
            sale_date DATETIME DEFAULT CURRENT_TIMESTAMP,
            FOREIGN KEY (product_sku)
                REFERENCES products(sku)
                ON DELETE CASCADE
        );
        """;

    try (Connection connection = connect();
         Statement statement = connection.createStatement()) {

        statement.execute(productsSql);
        statement.execute(movementsSql);
        statement.execute(customersSql);
        statement.execute(salesSql);

        if (!columnExists(connection, "sales", "customer_id")) {
    statement.execute("""
            ALTER TABLE sales
            ADD COLUMN customer_id INTEGER
            REFERENCES customers(id)
            """);
}

        System.out.println("Database initialized successfully.");

    } catch (SQLException e) {
        System.err.println("Database initialization failed:");
        e.printStackTrace();
    }
}
private static boolean columnExists(
        Connection connection, String table, String column)
        throws SQLException {

    String sql = "PRAGMA table_info(" + table + ")";

    try (Statement statement = connection.createStatement();
         var result = statement.executeQuery(sql)) {

        while (result.next()) {
            if (column.equalsIgnoreCase(
                    result.getString("name"))) {
                return true;
            }
        }
    }

    return false;
}
}
