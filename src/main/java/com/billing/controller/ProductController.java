package com.billing.controller;

import com.billing.model.Category;
import com.billing.model.Product;
import com.billing.service.ProductService;
import com.billing.util.Alerts;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

import java.sql.SQLException;

public class ProductController {

    private static final Category ALL_CATEGORIES = new Category(0, "All categories");

    @FXML
    private TextField searchField;
    @FXML
    private ComboBox<Category> categoryFilter;
    @FXML
    private TableView<Product> productTable;

    private final ProductService productService = new ProductService();

    @FXML
    private void initialize() {
        loadCategories();
        searchField.textProperty().addListener((observable, oldText, newText) -> loadProducts());
        categoryFilter.setOnAction(event -> loadProducts());
        loadProducts();
    }

    private void loadCategories() {
        Category selected = categoryFilter.getValue();
        try {
            categoryFilter.getItems().setAll(ALL_CATEGORIES);
            categoryFilter.getItems().addAll(productService.getCategories());
        } catch (SQLException e) {
            Alerts.error("Could not load categories: " + e.getMessage());
        }

        categoryFilter.setValue(ALL_CATEGORIES);
        if (selected != null) {
            for (Category category : categoryFilter.getItems()) {
                if (category.getId() == selected.getId()) {
                    categoryFilter.setValue(category);
                }
            }
        }
    }

    private void loadProducts() {
        Category category = categoryFilter.getValue();
        Integer categoryId = null;
        if (category != null && category.getId() != 0) {
            categoryId = category.getId();
        }

        try {
            productTable.getItems().setAll(productService.searchProducts(searchField.getText(), categoryId));
        } catch (SQLException e) {
            Alerts.error("Could not load products: " + e.getMessage());
        }
    }
}
