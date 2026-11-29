package com.billing.dao;

import com.billing.database.DBConnection;
import com.billing.model.ProductSales;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import static com.billing.util.MoneyUtils.fromPaise;

public class ReportDAO {

    public List<ProductSales> topProducts(String fromDate, String toDate) throws SQLException {
        List<ProductSales> rows = new ArrayList<>();
        String sql = """
                SELECT ii.product_name, ii.sku, SUM(ii.quantity) AS quantity_sold, SUM(ii.line_total) AS revenue
                FROM invoice_items ii
                JOIN invoices i ON i.id = ii.invoice_id
                WHERE i.status = 'ACTIVE'
                AND date(i.created_at) BETWEEN ? AND ?
                GROUP BY ii.product_id
                ORDER BY quantity_sold DESC, revenue DESC
                """;

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, fromDate);
            statement.setString(2, toDate);

            try (ResultSet resultSet = statement.executeQuery()) {
                int rank = 1;
                while (resultSet.next()) {
                    ProductSales row = new ProductSales();
                    row.setRank(rank++);
                    row.setProductName(resultSet.getString("product_name"));
                    row.setSku(resultSet.getString("sku"));
                    row.setQuantitySold(resultSet.getInt("quantity_sold"));
                    row.setRevenue(fromPaise(resultSet.getLong("revenue")));
                    rows.add(row);
                }
            }
        }
        return rows;
    }
}
