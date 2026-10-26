package com.billing.dao;

import com.billing.database.DBConnection;
import com.billing.model.Customer;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class CustomerDAO {

    public List<Customer> search(String keyword) throws SQLException {
        List<Customer> customers = new ArrayList<>();
        String sql = """
                SELECT * FROM customers
                WHERE LOWER(name) LIKE ? OR IFNULL(phone, '') LIKE ?
                ORDER BY name
                """;
        String pattern = "%" + keyword.trim().toLowerCase() + "%";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, pattern);
            statement.setString(2, pattern);

            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    Customer customer = new Customer();
                    customer.setId(resultSet.getInt("id"));
                    customer.setName(resultSet.getString("name"));
                    customer.setPhone(resultSet.getString("phone"));
                    customer.setEmail(resultSet.getString("email"));
                    customer.setAddress(resultSet.getString("address"));
                    customer.setCreatedAt(resultSet.getString("created_at"));
                    customer.setUpdatedAt(resultSet.getString("updated_at"));
                    customers.add(customer);
                }
            }
        }
        return customers;
    }

    public void insert(Customer customer) throws SQLException {
        String sql = """
                INSERT INTO customers (name, phone, email, address, created_at, updated_at)
                VALUES (?, ?, ?, ?, ?, ?)
                """;

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, customer.getName());
            statement.setString(2, customer.getPhone());
            statement.setString(3, customer.getEmail());
            statement.setString(4, customer.getAddress());
            statement.setString(5, customer.getCreatedAt());
            statement.setString(6, customer.getUpdatedAt());
            statement.executeUpdate();
        }
    }

    public void update(Customer customer) throws SQLException {
        String sql = """
                UPDATE customers
                SET name = ?, phone = ?, email = ?, address = ?, updated_at = ?
                WHERE id = ?
                """;

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, customer.getName());
            statement.setString(2, customer.getPhone());
            statement.setString(3, customer.getEmail());
            statement.setString(4, customer.getAddress());
            statement.setString(5, customer.getUpdatedAt());
            statement.setInt(6, customer.getId());
            statement.executeUpdate();
        }
    }

    public int count() throws SQLException {
        String sql = "SELECT COUNT(*) FROM customers";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            return resultSet.getInt(1);
        }
    }
}
