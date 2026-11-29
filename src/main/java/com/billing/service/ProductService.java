package com.billing.service;

import com.billing.dao.CategoryDAO;
import com.billing.dao.ProductDAO;
import com.billing.dao.StockTransactionDAO;
import com.billing.database.DBConnection;
import com.billing.model.Category;
import com.billing.model.Product;
import com.billing.model.StockTransaction;
import com.billing.model.TransactionType;
import com.billing.util.TimeUtils;
import com.billing.util.ValidationException;
import com.billing.util.ValidationUtils;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

public class ProductService {

    private final ProductDAO productDAO = new ProductDAO();
    private final CategoryDAO categoryDAO = new CategoryDAO();
    private final StockTransactionDAO transactionDAO = new StockTransactionDAO();

    public List<Product> searchProducts(String keyword, Integer categoryId) throws SQLException {
        return productDAO.search(keyword, categoryId);
    }

    public List<Category> getCategories() throws SQLException {
        return categoryDAO.findAll();
    }

    public int countProducts() throws SQLException {
        return productDAO.countActive();
    }

    public int countLowStock() throws SQLException {
        return productDAO.countLowStock();
    }

    public void addProduct(Product product, String categoryName) throws ValidationException, SQLException {
        validate(product);
        product.setCategoryId(findOrCreateCategory(categoryName));

        String now = TimeUtils.now();
        product.setCreatedAt(now);
        product.setUpdatedAt(now);

        try (Connection connection = DBConnection.getConnection()) {
            connection.setAutoCommit(false);
            try {
                int productId = productDAO.insert(connection, product);
                product.setId(productId);

                if (product.getStockQuantity() > 0) {
                    transactionDAO.insert(connection, openingTransaction(product, now));
                }
                connection.commit();
            } catch (SQLException e) {
                connection.rollback();
                throw e;
            }
        }
    }

    public void updateProduct(Product product, String categoryName) throws ValidationException, SQLException {
        validate(product);
        product.setCategoryId(findOrCreateCategory(categoryName));
        product.setUpdatedAt(TimeUtils.now());
        productDAO.update(product);
    }

    public boolean hasStockHistory(int productId) throws SQLException {
        return transactionDAO.existsForProduct(productId);
    }

    public void deleteProduct(int productId) throws ValidationException, SQLException {
        if (hasStockHistory(productId)) {
            throw new ValidationException("This product has stock history and cannot be deleted.");
        }
        productDAO.delete(productId);
    }

    public void deactivateProduct(int productId) throws SQLException {
        productDAO.setActive(productId, false, TimeUtils.now());
    }

    private void validate(Product product) throws ValidationException, SQLException {
        if (ValidationUtils.isBlank(product.getName())) {
            throw new ValidationException("Product name is required.");
        }
        if (product.getSellingPrice() == null) {
            throw new ValidationException("Selling price is required.");
        }
        if (product.getSellingPrice().compareTo(BigDecimal.ZERO) < 0) {
            throw new ValidationException("Selling price cannot be negative.");
        }
        if (product.getCostPrice() != null && product.getCostPrice().compareTo(BigDecimal.ZERO) < 0) {
            throw new ValidationException("Cost price cannot be negative.");
        }
        if (product.getStockQuantity() < 0) {
            throw new ValidationException("Stock cannot be negative.");
        }
        if (product.getReorderLevel() < 0) {
            throw new ValidationException("Reorder level cannot be negative.");
        }

        product.setName(product.getName().trim());
        product.setSku(ValidationUtils.emptyToNull(product.getSku()));
        product.setDescription(ValidationUtils.emptyToNull(product.getDescription()));

        if (product.getSku() != null) {
            Product existing = productDAO.findBySku(product.getSku());
            if (existing != null && existing.getId() != product.getId()) {
                throw new ValidationException("SKU '" + product.getSku() + "' is already used by " + existing.getName() + ".");
            }
        }
    }

    private Integer findOrCreateCategory(String categoryName) throws SQLException {
        if (ValidationUtils.isBlank(categoryName)) {
            return null;
        }

        Category category = categoryDAO.findByName(categoryName.trim());
        if (category != null) {
            return category.getId();
        }
        return categoryDAO.insert(categoryName.trim());
    }

    private StockTransaction openingTransaction(Product product, String now) {
        StockTransaction transaction = new StockTransaction();
        transaction.setProductId(product.getId());
        transaction.setType(TransactionType.OPENING);
        transaction.setQuantityChange(product.getStockQuantity());
        transaction.setStockBefore(0);
        transaction.setStockAfter(product.getStockQuantity());
        transaction.setNote("Opening stock");
        transaction.setCreatedAt(now);
        return transaction;
    }
}
