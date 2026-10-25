package com.billing.controller;

import com.billing.model.Product;
import com.billing.model.StockTransaction;
import com.billing.service.InventoryService;
import com.billing.util.Alerts;
import com.billing.util.ValidationException;
import com.billing.util.ValidationUtils;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.RadioButton;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

import java.sql.SQLException;

public class InventoryController {

    @FXML
    private TableView<Product> stockTable;
    @FXML
    private ComboBox<Product> productBox;
    @FXML
    private RadioButton inwardRadio;
    @FXML
    private TextField quantityField;
    @FXML
    private TextField noteField;
    @FXML
    private TableView<StockTransaction> historyTable;

    private final InventoryService inventoryService = new InventoryService();

    @FXML
    private void initialize() {
        stockTable.getSelectionModel().selectedItemProperty().addListener(
                (observable, oldProduct, newProduct) -> productBox.setValue(newProduct));
        loadData();
    }

    @FXML
    private void onSubmit() {
        Product product = productBox.getValue();
        if (product == null) {
            Alerts.error("Please select a product.");
            return;
        }

        try {
            int quantity = ValidationUtils.parseWholeNumber(quantityField.getText(), "Quantity");
            if (inwardRadio.isSelected()) {
                inventoryService.stockInward(product.getId(), quantity, noteField.getText());
            } else {
                inventoryService.stockOutward(product.getId(), quantity, noteField.getText());
            }
            quantityField.clear();
            noteField.clear();
            loadData();
        } catch (ValidationException e) {
            Alerts.error(e.getMessage());
        } catch (SQLException e) {
            Alerts.error("Database error: " + e.getMessage());
        }
    }

    private void loadData() {
        try {
            stockTable.getItems().setAll(inventoryService.getActiveProducts());
            productBox.getItems().setAll(stockTable.getItems());
            historyTable.getItems().setAll(inventoryService.getHistory());
        } catch (SQLException e) {
            Alerts.error("Could not load inventory: " + e.getMessage());
        }
    }
}
