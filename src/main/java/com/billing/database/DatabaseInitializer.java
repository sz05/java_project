package com.billing.database;

import java.io.File;
import java.sql.Connection;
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
                transaction_type TEXT NOT NULL CHECK (transaction_type IN ('OPENING', 'INWARD', 'OUTWARD')),
                quantity_change INTEGER NOT NULL,
                stock_before INTEGER NOT NULL,
                stock_after INTEGER NOT NULL,
                note TEXT,
                created_at TEXT NOT NULL
            )
            """;

    public static void initialize() throws SQLException {
        new File("data").mkdirs();

        try (Connection connection = DBConnection.getConnection();
             Statement statement = connection.createStatement()) {
            statement.execute(CREATE_CATEGORIES);
            statement.execute(CREATE_PRODUCTS);
            statement.execute(CREATE_CUSTOMERS);
            statement.execute(CREATE_STOCK_TRANSACTIONS);
        }
    }
}
