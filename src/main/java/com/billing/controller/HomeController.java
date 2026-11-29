package com.billing.controller;

import com.billing.service.CustomerService;
import com.billing.service.ProductService;
import com.billing.util.Alerts;
import javafx.fxml.FXML;
import javafx.scene.control.Label;

import java.sql.SQLException;

public class HomeController {

    @FXML
    private Label productCountLabel;
    @FXML
    private Label customerCountLabel;
    @FXML
    private Label lowStockLabel;

    private final ProductService productService = new ProductService();
    private final CustomerService customerService = new CustomerService();

    @FXML
    private void initialize() {
        try {
            productCountLabel.setText(String.valueOf(productService.countProducts()));
            customerCountLabel.setText(String.valueOf(customerService.countCustomers()));
            lowStockLabel.setText(String.valueOf(productService.countLowStock()));
        } catch (SQLException e) {
            Alerts.error("Could not load counts: " + e.getMessage());
        }
    }
}
