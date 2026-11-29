package com.billing.controller;

import com.billing.app.AppNavigator;
import javafx.fxml.FXML;

public class MainController {

    @FXML
    private void showHome() {
        AppNavigator.showScreen("home.fxml");
    }

    @FXML
    private void showProducts() {
        AppNavigator.showScreen("products.fxml");
    }

    @FXML
    private void showInventory() {
        AppNavigator.showScreen("inventory.fxml");
    }

    @FXML
    private void showCustomers() {
        AppNavigator.showScreen("customers.fxml");
    }

    @FXML
    private void showBilling() {
        AppNavigator.showScreen("billing.fxml");
    }

    @FXML
    private void showInvoices() {
        AppNavigator.showScreen("invoices.fxml");
    }

    @FXML
    private void showReports() {
        AppNavigator.showScreen("reports.fxml");
    }
}
