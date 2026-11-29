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

import java.io.File;
import java.io.IOException;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

public class InventoryService {

    private final ProductDAO productDAO = new ProductDAO();
    private final StockTransactionDAO transactionDAO = new StockTransactionDAO();
    private final BillImageService billImageService = new BillImageService();

    public List<Product> getActiveProducts() throws SQLException {
        return productDAO.findActive();
    }

    public List<StockTransaction> getHistory() throws SQLException {
        return transactionDAO.findAll();
    }

    public void stockInward(int productId, int quantity, String note, File billImage)
            throws ValidationException, SQLException {
        checkQuantity(quantity);

        String imagePath = null;
        if (billImage != null) {
            try {
                imagePath = billImageService.store(billImage);
            } catch (IOException e) {
                throw new ValidationException("Could not save the bill photo: " + e.getMessage());
            }
        }

        try {
            changeStock(productId, quantity, TransactionType.INWARD, note, imagePath);
        } catch (SQLException | ValidationException e) {
            billImageService.delete(imagePath);
            throw e;
        }
    }

    public void stockOutward(int productId, int quantity, String note) throws ValidationException, SQLException {
        checkQuantity(quantity);
        changeStock(productId, -quantity, TransactionType.OUTWARD, note, null);
    }

    public void applyStockChange(Connection connection, int productId, int quantityChange, TransactionType type,
                                 String note, Integer invoiceId, String billImagePath)
            throws ValidationException, SQLException {
        Product product = productDAO.findById(connection, productId);
        if (product == null) {
            throw new ValidationException("Product not found.");
        }

        int stockBefore = product.getStockQuantity();
        int stockAfter = stockBefore + quantityChange;
        if (stockAfter < 0) {
            throw new ValidationException("Not enough stock for " + product.getName()
                    + ". Only " + stockBefore + " units available.");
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
        transaction.setInvoiceId(invoiceId);
        transaction.setBillImagePath(billImagePath);
        transaction.setCreatedAt(now);
        transactionDAO.insert(connection, transaction);
    }

    private void checkQuantity(int quantity) throws ValidationException {
        if (quantity <= 0) {
            throw new ValidationException("Quantity must be greater than zero.");
        }
    }

    private void changeStock(int productId, int quantityChange, TransactionType type, String note, String imagePath)
            throws ValidationException, SQLException {
        try (Connection connection = DBConnection.getConnection()) {
            connection.setAutoCommit(false);
            try {
                applyStockChange(connection, productId, quantityChange, type, note, null, imagePath);
                connection.commit();
            } catch (SQLException | ValidationException e) {
                connection.rollback();
                throw e;
            }
        }
    }
}
