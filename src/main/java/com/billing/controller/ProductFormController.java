package com.billing.controller;

import com.billing.model.Category;
import com.billing.model.Product;
import com.billing.service.ProductService;
import com.billing.util.Alerts;
import com.billing.util.ValidationException;
import com.billing.util.ValidationUtils;
import javafx.fxml.FXML;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.sql.SQLException;

public class ProductFormController {

    @FXML
    private Label titleLabel;
    @FXML
    private TextField nameField;
    @FXML
    private TextField skuField;
    @FXML
    private ComboBox<String> categoryBox;
    @FXML
    private TextField sellingPriceField;
    @FXML
    private TextField costPriceField;
    @FXML
    private Label stockLabel;
    @FXML
    private TextField stockField;
    @FXML
    private TextField reorderField;
    @FXML
    private TextArea descriptionArea;
    @FXML
    private CheckBox activeCheckBox;

    private final ProductService productService = new ProductService();
    private Product product;

    @FXML
    private void initialize() {
        try {
            for (Category category : productService.getCategories()) {
                categoryBox.getItems().add(category.getName());
            }
        } catch (SQLException e) {
            Alerts.error("Could not load categories: " + e.getMessage());
        }
    }

    public void setProduct(Product product) {
        this.product = product;

        if (product == null) {
            titleLabel.setText("Add Product");
            activeCheckBox.setVisible(false);
            return;
        }

        titleLabel.setText("Edit Product");
        nameField.setText(product.getName());
        skuField.setText(product.getSku());
        categoryBox.getEditor().setText(product.getCategoryName());
        sellingPriceField.setText(product.getSellingPrice().toPlainString());
        if (product.getCostPrice() != null) {
            costPriceField.setText(product.getCostPrice().toPlainString());
        }
        stockLabel.setText("Current stock");
        stockField.setText(String.valueOf(product.getStockQuantity()));
        stockField.setDisable(true);
        reorderField.setText(String.valueOf(product.getReorderLevel()));
        descriptionArea.setText(product.getDescription());
        activeCheckBox.setSelected(product.isActive());
    }

    @FXML
    private void onSave() {
        try {
            Product formProduct = new Product();
            formProduct.setName(nameField.getText());
            formProduct.setSku(skuField.getText());
            formProduct.setSellingPrice(ValidationUtils.parseAmount(sellingPriceField.getText(), "Selling price"));
            formProduct.setCostPrice(ValidationUtils.parseAmount(costPriceField.getText(), "Cost price"));
            formProduct.setReorderLevel(ValidationUtils.parseWholeNumber(reorderField.getText(), "Reorder level"));
            formProduct.setDescription(descriptionArea.getText());
            String categoryName = categoryBox.getEditor().getText();

            if (product == null) {
                formProduct.setStockQuantity(ValidationUtils.parseWholeNumber(stockField.getText(), "Opening stock"));
                productService.addProduct(formProduct, categoryName);
            } else {
                formProduct.setId(product.getId());
                formProduct.setStockQuantity(product.getStockQuantity());
                formProduct.setActive(activeCheckBox.isSelected());
                productService.updateProduct(formProduct, categoryName);
            }
            close();
        } catch (ValidationException e) {
            Alerts.error(e.getMessage());
        } catch (SQLException e) {
            Alerts.error("Database error: " + e.getMessage());
        }
    }

    @FXML
    private void onCancel() {
        close();
    }

    private void close() {
        Stage stage = (Stage) nameField.getScene().getWindow();
        stage.close();
    }
}
