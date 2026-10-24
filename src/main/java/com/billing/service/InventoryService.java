package com.billing.service;

import com.billing.dao.ProductDAO;
import com.billing.dao.StockTransactionDAO;
import com.billing.database.DBConnection;
import com.billing.model.Product;
import com.billing.model.StockTransaction;
import com.billing.model.TransactionType;
import com.billing.util.TimeUtils;
import com.billing.util.ValidationException;
import com.billing.util.ValidationUtils;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

public class InventoryService {

    private final ProductDAO productDAO = new ProductDAO();
    private final StockTransactionDAO transactionDAO = new StockTransactionDAO();

    public List<Product> getActiveProducts() throws SQLException {
        return productDAO.findActive();
    }

    public List<StockTransaction> getHistory() throws SQLException {
        return transactionDAO.findAll();
    }

    public void stockInward(int productId, int quantity, String note) throws ValidationException, SQLException {
        checkQuantity(quantity);
        changeStock(productId, quantity, TransactionType.INWARD, note);
    }

    public void stockOutward(int productId, int quantity, String note) throws ValidationException, SQLException {
        checkQuantity(quantity);
        changeStock(productId, -quantity, TransactionType.OUTWARD, note);
    }

    private void checkQuantity(int quantity) throws ValidationException {
        if (quantity <= 0) {
            throw new ValidationException("Quantity must be greater than zero.");
        }
    }

    private void changeStock(int productId, int quantityChange, TransactionType type, String note)
            throws ValidationException, SQLException {
        try (Connection connection = DBConnection.getConnection()) {
            connection.setAutoCommit(false);
            try {
                Product product = productDAO.findById(connection, productId);
                if (product == null) {
                    throw new ValidationException("Product not found.");
                }
                if (!product.isActive()) {
                    throw new ValidationException("Product is inactive.");
                }

                int stockBefore = product.getStockQuantity();
                int stockAfter = stockBefore + quantityChange;
                if (stockAfter < 0) {
                    throw new ValidationException("Not enough stock. Only " + stockBefore + " units available.");
                }

                String now = TimeUtils.now();
                productDAO.updateStock(connection, productId, stockAfter, now);

                StockTransaction transaction = new StockTransaction();
                transaction.setProductId(productId);
                transaction.setType(type);
                transaction.setQuantityChange(quantityChange);
                transaction.setStockBefore(stockBefore);
                transaction.setStockAfter(stockAfter);
                transaction.setNote(ValidationUtils.emptyToNull(note));
                transaction.setCreatedAt(now);
                transactionDAO.insert(connection, transaction);

                connection.commit();
            } catch (SQLException | ValidationException e) {
                connection.rollback();
                throw e;
            }
        }
    }
}
