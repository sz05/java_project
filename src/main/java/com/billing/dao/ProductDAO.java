package com.billing.dao;

import com.billing.database.DBConnection;
import com.billing.model.Product;

import static com.billing.util.MoneyUtils.fromPaise;
import static com.billing.util.MoneyUtils.toPaise;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

public class ProductDAO {

    private static final String SELECT_PRODUCTS = """
            SELECT p.*, c.name AS category_name
            FROM products p
            LEFT JOIN categories c ON p.category_id = c.id
            """;

    public List<Product> search(String keyword, Integer categoryId) throws SQLException {
        String sql = SELECT_PRODUCTS + """
                WHERE (LOWER(p.name) LIKE ? OR LOWER(IFNULL(p.sku, '')) LIKE ?)
                AND (? IS NULL OR p.category_id = ?)
                ORDER BY p.name
                """;
        String pattern = "%" + keyword.trim().toLowerCase() + "%";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, pattern);
            statement.setString(2, pattern);
            statement.setObject(3, categoryId);
            statement.setObject(4, categoryId);
            return readProducts(statement);
        }
    }

    public List<Product> findActive() throws SQLException {
        String sql = SELECT_PRODUCTS + " WHERE p.is_active = 1 ORDER BY p.name";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            return readProducts(statement);
        }
    }

    public Product findById(Connection connection, int id) throws SQLException {
        String sql = SELECT_PRODUCTS + " WHERE p.id = ?";

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, id);
            List<Product> products = readProducts(statement);
            return products.isEmpty() ? null : products.get(0);
        }
    }

    public Product findBySku(String sku) throws SQLException {
        String sql = SELECT_PRODUCTS + " WHERE p.sku = ?";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, sku);
            List<Product> products = readProducts(statement);
            return products.isEmpty() ? null : products.get(0);
        }
    }

    public int insert(Connection connection, Product product) throws SQLException {
        String sql = """
                INSERT INTO products (name, sku, category_id, selling_price, cost_price,
                                      stock_quantity, reorder_level, description, is_active, created_at, updated_at)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                """;

        try (PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            statement.setString(1, product.getName());
            statement.setString(2, product.getSku());
            statement.setObject(3, product.getCategoryId());
            statement.setLong(4, toPaise(product.getSellingPrice()));
            setNullableAmount(statement, 5, product.getCostPrice());
            statement.setInt(6, product.getStockQuantity());
            statement.setInt(7, product.getReorderLevel());
            statement.setString(8, product.getDescription());
            statement.setBoolean(9, product.isActive());
            statement.setString(10, product.getCreatedAt());
            statement.setString(11, product.getUpdatedAt());
            statement.executeUpdate();

            try (ResultSet keys = statement.getGeneratedKeys()) {
                keys.next();
                return keys.getInt(1);
            }
        }
    }

    public void update(Product product) throws SQLException {
        String sql = """
                UPDATE products
                SET name = ?, sku = ?, category_id = ?, selling_price = ?, cost_price = ?,
                    reorder_level = ?, description = ?, is_active = ?, updated_at = ?
                WHERE id = ?
                """;

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, product.getName());
            statement.setString(2, product.getSku());
            statement.setObject(3, product.getCategoryId());
            statement.setLong(4, toPaise(product.getSellingPrice()));
            setNullableAmount(statement, 5, product.getCostPrice());
            statement.setInt(6, product.getReorderLevel());
            statement.setString(7, product.getDescription());
            statement.setBoolean(8, product.isActive());
            statement.setString(9, product.getUpdatedAt());
            statement.setInt(10, product.getId());
            statement.executeUpdate();
        }
    }

    public void updateStock(Connection connection, int productId, int newStock, String updatedAt) throws SQLException {
        String sql = "UPDATE products SET stock_quantity = ?, updated_at = ? WHERE id = ?";

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, newStock);
            statement.setString(2, updatedAt);
            statement.setInt(3, productId);
            statement.executeUpdate();
        }
    }

    public void setActive(int productId, boolean active, String updatedAt) throws SQLException {
        String sql = "UPDATE products SET is_active = ?, updated_at = ? WHERE id = ?";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setBoolean(1, active);
            statement.setString(2, updatedAt);
            statement.setInt(3, productId);
            statement.executeUpdate();
        }
    }

    public void delete(int productId) throws SQLException {
        String sql = "DELETE FROM products WHERE id = ?";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, productId);
            statement.executeUpdate();
        }
    }

    public int countActive() throws SQLException {
        String sql = "SELECT COUNT(*) FROM products WHERE is_active = 1";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            return resultSet.getInt(1);
        }
    }

    public int countLowStock() throws SQLException {
        String sql = "SELECT COUNT(*) FROM products WHERE is_active = 1 AND stock_quantity <= reorder_level";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            return resultSet.getInt(1);
        }
    }

    private List<Product> readProducts(PreparedStatement statement) throws SQLException {
        List<Product> products = new ArrayList<>();

        try (ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                Product product = new Product();
                product.setId(resultSet.getInt("id"));
                product.setName(resultSet.getString("name"));
                product.setSku(resultSet.getString("sku"));
                int categoryId = resultSet.getInt("category_id");
                if (!resultSet.wasNull()) {
                    product.setCategoryId(categoryId);
                }
                product.setCategoryName(resultSet.getString("category_name"));
                product.setSellingPrice(fromPaise(resultSet.getLong("selling_price")));

                long costPaise = resultSet.getLong("cost_price");
                if (!resultSet.wasNull()) {
                    product.setCostPrice(fromPaise(costPaise));
                }

                product.setStockQuantity(resultSet.getInt("stock_quantity"));
                product.setReorderLevel(resultSet.getInt("reorder_level"));
                product.setDescription(resultSet.getString("description"));
                product.setActive(resultSet.getBoolean("is_active"));
                product.setCreatedAt(resultSet.getString("created_at"));
                product.setUpdatedAt(resultSet.getString("updated_at"));
                products.add(product);
            }
        }
        return products;
    }

    private void setNullableAmount(PreparedStatement statement, int index, BigDecimal amount) throws SQLException {
        if (amount == null) {
            statement.setNull(index, Types.INTEGER);
        } else {
            statement.setLong(index, toPaise(amount));
        }
    }

}
