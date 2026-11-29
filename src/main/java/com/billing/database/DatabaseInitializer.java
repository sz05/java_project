package com.billing.database;

import java.io.File;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class DatabaseInitializer {

    private static final String CREATE_CATEGORIES = """
            CREATE TABLE IF NOT EXISTS categories (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                name TEXT NOT NULL UNIQUE COLLATE NOCASE
            )
            """;

    private static final String CREATE_PRODUCTS = """
            CREATE TABLE IF NOT EXISTS products (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                name TEXT NOT NULL,
                sku TEXT UNIQUE COLLATE NOCASE,
                category_id INTEGER REFERENCES categories(id),
                selling_price INTEGER NOT NULL CHECK (selling_price >= 0),
                cost_price INTEGER CHECK (cost_price >= 0),
                stock_quantity INTEGER NOT NULL DEFAULT 0 CHECK (stock_quantity >= 0),
                reorder_level INTEGER NOT NULL DEFAULT 5,
                description TEXT,
                is_active INTEGER NOT NULL DEFAULT 1,
                created_at TEXT NOT NULL,
                updated_at TEXT NOT NULL
            )
            """;

    private static final String CREATE_CUSTOMERS = """
            CREATE TABLE IF NOT EXISTS customers (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                name TEXT NOT NULL,
                phone TEXT,
                email TEXT,
                address TEXT,
                created_at TEXT NOT NULL,
                updated_at TEXT NOT NULL
            )
            """;

    private static final String CREATE_STOCK_TRANSACTIONS = """
            CREATE TABLE IF NOT EXISTS stock_transactions (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                product_id INTEGER NOT NULL REFERENCES products(id),
                transaction_type TEXT NOT NULL
                    CHECK (transaction_type IN ('OPENING', 'INWARD', 'OUTWARD', 'SALE', 'RETURN')),
                quantity_change INTEGER NOT NULL,
                stock_before INTEGER NOT NULL,
                stock_after INTEGER NOT NULL,
                note TEXT,
                invoice_id INTEGER REFERENCES invoices(id),
                bill_image_path TEXT,
                created_at TEXT NOT NULL
            )
            """;

    private static final String CREATE_INVOICES = """
            CREATE TABLE IF NOT EXISTS invoices (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                invoice_number TEXT NOT NULL UNIQUE,
                invoice_year INTEGER NOT NULL,
                year_sequence INTEGER NOT NULL,
                customer_id INTEGER REFERENCES customers(id),
                customer_name TEXT NOT NULL,
                subtotal INTEGER NOT NULL,
                discount_type TEXT NOT NULL CHECK (discount_type IN ('PERCENT', 'FLAT')),
                discount_value INTEGER NOT NULL DEFAULT 0,
                discount_amount INTEGER NOT NULL DEFAULT 0,
                taxable_amount INTEGER NOT NULL,
                gst_rate INTEGER NOT NULL DEFAULT 18,
                gst_amount INTEGER NOT NULL,
                grand_total INTEGER NOT NULL,
                is_paid INTEGER NOT NULL DEFAULT 0,
                status TEXT NOT NULL DEFAULT 'ACTIVE' CHECK (status IN ('ACTIVE', 'CANCELLED')),
                created_at TEXT NOT NULL,
                cancelled_at TEXT,
                UNIQUE (invoice_year, year_sequence)
            )
            """;

    private static final String CREATE_INVOICE_ITEMS = """
            CREATE TABLE IF NOT EXISTS invoice_items (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                invoice_id INTEGER NOT NULL REFERENCES invoices(id),
                product_id INTEGER NOT NULL REFERENCES products(id),
                product_name TEXT NOT NULL,
                sku TEXT,
                unit_price INTEGER NOT NULL,
                quantity INTEGER NOT NULL CHECK (quantity > 0),
                line_total INTEGER NOT NULL
            )
            """;

    public static void initialize() throws SQLException {
        new File("data/bills").mkdirs();

        try (Connection connection = DBConnection.getConnection();
             Statement statement = connection.createStatement()) {
            statement.execute(CREATE_CATEGORIES);
            statement.execute(CREATE_PRODUCTS);
            statement.execute(CREATE_CUSTOMERS);
            statement.execute(CREATE_INVOICES);
            statement.execute(CREATE_INVOICE_ITEMS);
            statement.execute(CREATE_STOCK_TRANSACTIONS);

            if (!hasColumn(connection, "products", "reorder_level")) {
                statement.execute("ALTER TABLE products ADD COLUMN reorder_level INTEGER NOT NULL DEFAULT 5");
            }
            if (!hasColumn(connection, "stock_transactions", "invoice_id")) {
                upgradeStockTransactions(connection);
            }
        }
    }

    private static boolean hasColumn(Connection connection, String table, String column) throws SQLException {
        try (Statement statement = connection.createStatement();
             ResultSet resultSet = statement.executeQuery("PRAGMA table_info(" + table + ")")) {
            while (resultSet.next()) {
                if (resultSet.getString("name").equals(column)) {
                    return true;
                }
            }
        }
        return false;
    }

    private static void upgradeStockTransactions(Connection connection) throws SQLException {
        connection.setAutoCommit(false);
        try (Statement statement = connection.createStatement()) {
            statement.execute("ALTER TABLE stock_transactions RENAME TO stock_transactions_old");
            statement.execute(CREATE_STOCK_TRANSACTIONS);
            statement.execute("""
                    INSERT INTO stock_transactions (id, product_id, transaction_type, quantity_change,
                                                    stock_before, stock_after, note, created_at)
                    SELECT id, product_id, transaction_type, quantity_change,
                           stock_before, stock_after, note, created_at
                    FROM stock_transactions_old
                    """);
            statement.execute("DROP TABLE stock_transactions_old");
            connection.commit();
        } catch (SQLException e) {
            connection.rollback();
            throw e;
        } finally {
            connection.setAutoCommit(true);
        }
    }
}
