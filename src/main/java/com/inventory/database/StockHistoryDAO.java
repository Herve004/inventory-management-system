package com.inventory.database;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class StockHistoryDAO {

    
public static class StockMovement {

    private final String productName;
    private final String productSku;
    private final String movementType;
    private final int quantity;
    private final String movementDate;

    public StockMovement(
            String productName,
            String productSku,
            String movementType,
            int quantity,
            String movementDate) {

        this.productName = productName;
        this.productSku = productSku;
        this.movementType = movementType;
        this.quantity = quantity;
        this.movementDate = movementDate;
    }

    public String getProductName() {
        return productName;
    }

    public String getProductSku() {
        return productSku;
    }

    public String getMovementType() {
        return movementType;
    }

    public int getQuantity() {
        return quantity;
    }

    public String getMovementDate() {
        return movementDate;
    }
}


    public List<StockMovement> getAllMovements() throws SQLException {

        List<StockMovement> movements = new ArrayList<>();

        String sql = """
        SELECT p.name, sm.product_sku, sm.movement_type,
               sm.quantity, sm.movement_date
        FROM stock_movements sm
        JOIN products p ON sm.product_sku = p.sku
        ORDER BY sm.id DESC
        """;

        try (Connection connection = Database.connect();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {

            while (result.next()) {
                movements.add(new StockMovement(
                        result.getString("name"),
                        result.getString("product_sku"),
                        result.getString("movement_type"),
                        result.getInt("quantity"),
                        result.getString("movement_date")
                ));
            }
        }

        return movements;
    }
}
