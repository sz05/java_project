package com.billing.dao;

import com.billing.model.InvoiceItem;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import static com.billing.util.MoneyUtils.fromPaise;
import static com.billing.util.MoneyUtils.toPaise;

public class InvoiceItemDAO {

    public void insert(Connection connection, InvoiceItem item) throws SQLException {
        String sql = """
                INSERT INTO invoice_items (invoice_id, product_id, product_name, sku, unit_price, quantity, line_total)
                VALUES (?, ?, ?, ?, ?, ?, ?)
                """;

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, item.getInvoiceId());
            statement.setInt(2, item.getProductId());
            statement.setString(3, item.getProductName());
            statement.setString(4, item.getSku());
            statement.setLong(5, toPaise(item.getUnitPrice()));
            statement.setInt(6, item.getQuantity());
            statement.setLong(7, toPaise(item.getLineTotal()));
            statement.executeUpdate();
        }
    }

    public List<InvoiceItem> findByInvoice(Connection connection, int invoiceId) throws SQLException {
        List<InvoiceItem> items = new ArrayList<>();
        String sql = "SELECT * FROM invoice_items WHERE invoice_id = ? ORDER BY id";

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, invoiceId);
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    InvoiceItem item = new InvoiceItem();
                    item.setId(resultSet.getInt("id"));
                    item.setInvoiceId(resultSet.getInt("invoice_id"));
                    item.setProductId(resultSet.getInt("product_id"));
                    item.setProductName(resultSet.getString("product_name"));
                    item.setSku(resultSet.getString("sku"));
                    item.setUnitPrice(fromPaise(resultSet.getLong("unit_price")));
                    item.setQuantity(resultSet.getInt("quantity"));
                    item.setLineTotal(fromPaise(resultSet.getLong("line_total")));
                    items.add(item);
                }
            }
        }
        return items;
    }
}
