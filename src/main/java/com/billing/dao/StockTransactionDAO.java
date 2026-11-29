package com.billing.dao;

import com.billing.database.DBConnection;
import com.billing.model.StockTransaction;
import com.billing.model.TransactionType;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class StockTransactionDAO {

    public void insert(Connection connection, StockTransaction transaction) throws SQLException {
        String sql = """
                INSERT INTO stock_transactions (product_id, transaction_type, quantity_change,
                                                stock_before, stock_after, note, invoice_id,
                                                bill_image_path, created_at)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)
                """;

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, transaction.getProductId());
            statement.setString(2, transaction.getType().name());
            statement.setInt(3, transaction.getQuantityChange());
            statement.setInt(4, transaction.getStockBefore());
            statement.setInt(5, transaction.getStockAfter());
            statement.setString(6, transaction.getNote());
            statement.setObject(7, transaction.getInvoiceId());
            statement.setString(8, transaction.getBillImagePath());
            statement.setString(9, transaction.getCreatedAt());
            statement.executeUpdate();
        }
    }

    public List<StockTransaction> findAll() throws SQLException {
        List<StockTransaction> transactions = new ArrayList<>();
        String sql = """
                SELECT t.*, p.name AS product_name
                FROM stock_transactions t
                JOIN products p ON t.product_id = p.id
                ORDER BY t.id DESC
                """;

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                StockTransaction transaction = new StockTransaction();
                transaction.setId(resultSet.getInt("id"));
                transaction.setProductId(resultSet.getInt("product_id"));
                transaction.setProductName(resultSet.getString("product_name"));
                transaction.setType(TransactionType.valueOf(resultSet.getString("transaction_type")));
                transaction.setQuantityChange(resultSet.getInt("quantity_change"));
                transaction.setStockBefore(resultSet.getInt("stock_before"));
                transaction.setStockAfter(resultSet.getInt("stock_after"));
                transaction.setNote(resultSet.getString("note"));
                int invoiceId = resultSet.getInt("invoice_id");
                if (!resultSet.wasNull()) {
                    transaction.setInvoiceId(invoiceId);
                }
                transaction.setBillImagePath(resultSet.getString("bill_image_path"));
                transaction.setCreatedAt(resultSet.getString("created_at"));
                transactions.add(transaction);
            }
        }
        return transactions;
    }

    public boolean existsForProduct(int productId) throws SQLException {
        String sql = "SELECT 1 FROM stock_transactions WHERE product_id = ? LIMIT 1";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, productId);
            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next();
            }
        }
    }
}
