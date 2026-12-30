
package com.inventory.database;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class CustomerDAO {

    public void addCustomer(String name, String phone, String email)
            throws SQLException {

        validateName(name);

        String sql = """
                INSERT INTO customers (name, phone, email)
                VALUES (?, ?, ?)
                """;

        try (Connection connection = Database.connect();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setString(1, name.trim());
            statement.setString(2, phone);
            statement.setString(3, email);

            statement.executeUpdate();
        }
    }

    public void updateCustomer(
            int id, String name, String phone, String email)
            throws SQLException {

        validateName(name);

        String sql = """
                UPDATE customers
                SET name = ?, phone = ?, email = ?
                WHERE id = ?
                """;

        try (Connection connection = Database.connect();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setString(1, name.trim());
            statement.setString(2, phone);
            statement.setString(3, email);
            statement.setInt(4, id);

            if (statement.executeUpdate() == 0) {
                throw new SQLException("Customer no longer exists.");
            }
        }
    }

    private void validateName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Customer name cannot be empty.");
        }
    }

    public List<Customer> getAllCustomers() throws SQLException {

        List<Customer> customers = new ArrayList<>();

        String sql = """
                SELECT id, name, phone, email, created_at
                FROM customers
                ORDER BY id DESC
                """;

        try (Connection connection = Database.connect();
             PreparedStatement statement =
                     connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {

            while (result.next()) {
                customers.add(new Customer(
                        result.getInt("id"),
                        result.getString("name"),
                        result.getString("phone"),
                        result.getString("email"),
                        result.getString("created_at")
                ));
            }
        }

        return customers;
    }

    public static class Customer {

        private final int id;
        private final String name;
        private final String phone;
        private final String email;
        private final String createdAt;

        public Customer(int id, String name,
                        String phone, String email, String createdAt) {
            this.id = id;
            this.name = name;
            this.phone = phone;
            this.email = email;
            this.createdAt = createdAt;
        }

        public int getId() {
            return id;
        }

        public String getName() {
            return name;
        }

        public String getPhone() {
            return phone;
        }

        public String getEmail() {
            return email;
        }

        public String getCreatedAt() {
            return createdAt;
        }

        @Override
        public String toString() {
            return name;
        }
    }
}
