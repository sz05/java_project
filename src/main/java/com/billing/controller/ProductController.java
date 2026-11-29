package com.billing.controller;

import com.billing.app.AppNavigator;
import com.billing.model.Category;
import com.billing.model.Product;
import com.billing.service.ProductService;
import com.billing.util.Alerts;
import com.billing.util.TableStyles;
import com.billing.util.ValidationException;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

import java.io.IOException;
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
        TableStyles.highlightLowStock(productTable);
        loadCategories();
        searchField.textProperty().addListener((observable, oldText, newText) -> loadProducts());
        categoryFilter.setOnAction(event -> loadProducts());
        loadProducts();
    }

    @FXML
    private void onAdd() {
        openForm(null);
    }

    @FXML
    private void onEdit() {
        Product selected = productTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            Alerts.info("Please select a product to edit.");
            return;
        }
        openForm(selected);
    }

    @FXML
    private void onDelete() {
        Product selected = productTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            Alerts.info("Please select a product to delete.");
            return;
        }

        try {
            if (productService.hasStockHistory(selected.getId())) {
                boolean deactivate = Alerts.confirm(selected.getName() + " has stock history, so it cannot be deleted.\n"
                        + "Do you want to mark it as inactive instead?");
                if (deactivate) {
                    productService.deactivateProduct(selected.getId());
                }
            } else if (Alerts.confirm("Delete " + selected.getName() + "?")) {
                productService.deleteProduct(selected.getId());
            }
            loadProducts();
        } catch (ValidationException e) {
            Alerts.error(e.getMessage());
        } catch (SQLException e) {
            Alerts.error("Database error: " + e.getMessage());
        }
    }

    private void openForm(Product product) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/product_form.fxml"));
            Parent form = loader.load();
            ProductFormController formController = loader.getController();
            formController.setProduct(product);

            AppNavigator.showDialog(form, product == null ? "Add Product" : "Edit Product");

            loadCategories();
            loadProducts();
        } catch (IOException e) {
            Alerts.error("Could not open the product form: " + e.getMessage());
        }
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
