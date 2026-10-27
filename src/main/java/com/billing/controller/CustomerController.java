package com.billing.controller;

import com.billing.app.AppNavigator;
import com.billing.model.Customer;
import com.billing.service.CustomerService;
import com.billing.util.Alerts;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

import java.io.IOException;
import java.sql.SQLException;

public class CustomerController {

    @FXML
    private TextField searchField;
    @FXML
    private TableView<Customer> customerTable;

    private final CustomerService customerService = new CustomerService();

    @FXML
    private void initialize() {
        searchField.textProperty().addListener((observable, oldText, newText) -> loadCustomers());
        loadCustomers();
    }

    @FXML
    private void onAdd() {
        openForm(null);
    }

    @FXML
    private void onEdit() {
        Customer selected = customerTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            Alerts.info("Please select a customer to edit.");
            return;
        }
        openForm(selected);
    }

    private void openForm(Customer customer) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/customer_form.fxml"));
            Parent form = loader.load();
            CustomerFormController formController = loader.getController();
            formController.setCustomer(customer);

            AppNavigator.showDialog(form, customer == null ? "Add Customer" : "Edit Customer");

            loadCustomers();
        } catch (IOException e) {
            Alerts.error("Could not open the customer form: " + e.getMessage());
        }
    }

    private void loadCustomers() {
        try {
            customerTable.getItems().setAll(customerService.searchCustomers(searchField.getText()));
        } catch (SQLException e) {
            Alerts.error("Could not load customers: " + e.getMessage());
        }
    }
}
