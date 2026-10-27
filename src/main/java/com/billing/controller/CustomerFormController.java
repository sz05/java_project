package com.billing.controller;

import com.billing.model.Customer;
import com.billing.service.CustomerService;
import com.billing.util.Alerts;
import com.billing.util.ValidationException;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.sql.SQLException;

public class CustomerFormController {

    @FXML
    private Label titleLabel;
    @FXML
    private TextField nameField;
    @FXML
    private TextField phoneField;
    @FXML
    private TextField emailField;
    @FXML
    private TextArea addressArea;

    private final CustomerService customerService = new CustomerService();
    private Customer customer;

    public void setCustomer(Customer customer) {
        this.customer = customer;

        if (customer == null) {
            titleLabel.setText("Add Customer");
            return;
        }

        titleLabel.setText("Edit Customer");
        nameField.setText(customer.getName());
        phoneField.setText(customer.getPhone());
        emailField.setText(customer.getEmail());
        addressArea.setText(customer.getAddress());
    }

    @FXML
    private void onSave() {
        try {
            Customer formCustomer = new Customer();
            formCustomer.setName(nameField.getText());
            formCustomer.setPhone(phoneField.getText());
            formCustomer.setEmail(emailField.getText());
            formCustomer.setAddress(addressArea.getText());

            if (customer == null) {
                customerService.addCustomer(formCustomer);
            } else {
                formCustomer.setId(customer.getId());
                customerService.updateCustomer(formCustomer);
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
