package com.billing.dao;

import com.billing.database.DBConnection;
import com.billing.model.DiscountType;
import com.billing.model.Invoice;
import com.billing.model.InvoiceStatus;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import static com.billing.util.MoneyUtils.fromPaise;
import static com.billing.util.MoneyUtils.toPaise;

public class InvoiceDAO {

    public int nextSequence(Connection connection, int year) throws SQLException {
        String sql = "SELECT COALESCE(MAX(year_sequence), 0) + 1 FROM invoices WHERE invoice_year = ?";

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, year);
            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.getInt(1);
            }
        }
    }

    public int insert(Connection connection, Invoice invoice) throws SQLException {
        String sql = """
                INSERT INTO invoices (invoice_number, invoice_year, year_sequence, customer_id, customer_name,
                                      subtotal, discount_type, discount_value, discount_amount, taxable_amount,
                                      gst_rate, gst_amount, grand_total, is_paid, status, created_at)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                """;

        try (PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            statement.setString(1, invoice.getInvoiceNumber());
            statement.setInt(2, invoice.getInvoiceYear());
            statement.setInt(3, invoice.getYearSequence());
            statement.setObject(4, invoice.getCustomerId());
            statement.setString(5, invoice.getCustomerName());
            statement.setLong(6, toPaise(invoice.getSubtotal()));
            statement.setString(7, invoice.getDiscountType().name());
            statement.setLong(8, toPaise(invoice.getDiscountValue()));
            statement.setLong(9, toPaise(invoice.getDiscountAmount()));
            statement.setLong(10, toPaise(invoice.getTaxableAmount()));
            statement.setInt(11, invoice.getGstRate());
            statement.setLong(12, toPaise(invoice.getGstAmount()));
            statement.setLong(13, toPaise(invoice.getGrandTotal()));
            statement.setBoolean(14, invoice.isPaid());
            statement.setString(15, invoice.getStatus().name());
            statement.setString(16, invoice.getCreatedAt());
            statement.executeUpdate();

            try (ResultSet keys = statement.getGeneratedKeys()) {
                keys.next();
                return keys.getInt(1);
            }
        }
    }

    public List<Invoice> search(String keyword, String fromDate, String toDate) throws SQLException {
        String sql = """
                SELECT * FROM invoices
                WHERE (LOWER(invoice_number) LIKE ? OR LOWER(customer_name) LIKE ?)
                AND (? IS NULL OR date(created_at) >= ?)
                AND (? IS NULL OR date(created_at) <= ?)
                ORDER BY id DESC
                """;
        String pattern = "%" + keyword.trim().toLowerCase() + "%";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, pattern);
            statement.setString(2, pattern);
            statement.setString(3, fromDate);
            statement.setString(4, fromDate);
            statement.setString(5, toDate);
            statement.setString(6, toDate);
            return readInvoices(statement);
        }
    }

    public Invoice findById(Connection connection, int id) throws SQLException {
        String sql = "SELECT * FROM invoices WHERE id = ?";

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, id);
            List<Invoice> invoices = readInvoices(statement);
            return invoices.isEmpty() ? null : invoices.get(0);
        }
    }

    public void setPaid(int id, boolean paid) throws SQLException {
        String sql = "UPDATE invoices SET is_paid = ? WHERE id = ?";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setBoolean(1, paid);
            statement.setInt(2, id);
            statement.executeUpdate();
        }
    }

    public void markCancelled(Connection connection, int id, String cancelledAt) throws SQLException {
        String sql = "UPDATE invoices SET status = 'CANCELLED', cancelled_at = ? WHERE id = ?";

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, cancelledAt);
            statement.setInt(2, id);
            statement.executeUpdate();
        }
    }

    private List<Invoice> readInvoices(PreparedStatement statement) throws SQLException {
        List<Invoice> invoices = new ArrayList<>();

        try (ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                Invoice invoice = new Invoice();
                invoice.setId(resultSet.getInt("id"));
                invoice.setInvoiceNumber(resultSet.getString("invoice_number"));
                invoice.setInvoiceYear(resultSet.getInt("invoice_year"));
                invoice.setYearSequence(resultSet.getInt("year_sequence"));
                int customerId = resultSet.getInt("customer_id");
                if (!resultSet.wasNull()) {
                    invoice.setCustomerId(customerId);
                }
                invoice.setCustomerName(resultSet.getString("customer_name"));
                invoice.setSubtotal(fromPaise(resultSet.getLong("subtotal")));
                invoice.setDiscountType(DiscountType.valueOf(resultSet.getString("discount_type")));
                invoice.setDiscountValue(fromPaise(resultSet.getLong("discount_value")));
                invoice.setDiscountAmount(fromPaise(resultSet.getLong("discount_amount")));
                invoice.setTaxableAmount(fromPaise(resultSet.getLong("taxable_amount")));
                invoice.setGstRate(resultSet.getInt("gst_rate"));
                invoice.setGstAmount(fromPaise(resultSet.getLong("gst_amount")));
                invoice.setGrandTotal(fromPaise(resultSet.getLong("grand_total")));
                invoice.setPaid(resultSet.getBoolean("is_paid"));
                invoice.setStatus(InvoiceStatus.valueOf(resultSet.getString("status")));
                invoice.setCreatedAt(resultSet.getString("created_at"));
                invoice.setCancelledAt(resultSet.getString("cancelled_at"));
                invoices.add(invoice);
            }
        }
        return invoices;
    }
}
