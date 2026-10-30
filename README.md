# Small Business Billing & Inventory Management System

A desktop app for a small shop to manage products, stock and customers.
Built with Java 21, JavaFX, SQLite (JDBC) and Maven.

This is **Checkpoint 1**: products, manual inventory and customers.
Billing, invoices and reports come in the next checkpoint.

## How to run

You need Java 21 and Maven.

```bash
mvn javafx:run
```

Run the tests with:

```bash
mvn test
```

The database is created automatically at `data/billing.db` the first time the app starts.

## Project structure

```
src/main/java/com/billing/
  app/         Main class and screen navigation
  controller/  JavaFX controllers (read input, call services, update UI)
  service/     Validation and business rules
  dao/         SQL queries using JDBC
  database/    Connection and table creation
  model/       Product, Category, Customer, StockTransaction
  util/        Validation helpers, alerts, time
src/main/resources/
  fxml/        Screen layouts
  css/         Styles
```

Flow: JavaFX screen → Controller → Service → DAO → SQLite

## Database

| Table | Purpose |
|---|---|
| categories | Product categories |
| products | Products with price and current stock |
| customers | Customer details |
| stock_transactions | Every stock movement (OPENING, INWARD, OUTWARD) |

Prices are stored as whole paise (₹400.50 is saved as `40050`) and shown as `BigDecimal` in Java.
Foreign keys are switched on for every connection.

## Features

**Products**
- Add, edit, search by name or SKU, filter by category
- Opening stock is saved as an `OPENING` transaction
- A product with stock history cannot be deleted, it can only be marked inactive

**Inventory**
- See current stock of active products
- Stock inward and stock outward with an optional note
- Stock can never go below zero
- Stock update and history row are saved in one database transaction

**Customers**
- Add, edit, search by name or phone

## Manual test checklist

1. Start the app and click through Home, Products, Inventory and Customers.
2. Add product `Logitech Mouse`, price `400`, opening stock `50`.
3. Edit its price, search for "logitech", filter by its category.
4. Try a negative price or text in the price field and check it is rejected.
5. In Inventory, check stock is 50 with an OPENING entry in history.
6. Add 20 units (stock 70), remove 5 units (stock 65).
7. Try to remove 100 units and check it is rejected and nothing changes.
8. Try to delete the product and check it offers to mark it inactive instead.
9. Add a customer, edit them, search by name and by phone.
10. Close and reopen the app. Everything should still be there.
