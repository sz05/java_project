package com.billing.controller;

import com.billing.app.AppNavigator;
import com.billing.model.Invoice;
import com.billing.service.InvoiceService;
import com.billing.util.Alerts;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.DatePicker;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

import java.io.IOException;
import java.sql.SQLException;

public class InvoiceListController {

    @FXML
    private TextField searchField;
    @FXML
    private DatePicker fromDatePicker;
    @FXML
    private DatePicker toDatePicker;
    @FXML
    private TableView<Invoice> invoiceTable;

    private final InvoiceService invoiceService = new InvoiceService();

    @FXML
    private void initialize() {
        searchField.textProperty().addListener((observable, oldText, newText) -> loadInvoices());
        invoiceTable.setOnMouseClicked(event -> {
            if (event.getClickCount() == 2) {
                onView();
            }
        });
        loadInvoices();
    }

    @FXML
    private void onSearch() {
        loadInvoices();
    }

    @FXML
    private void onReset() {
        searchField.clear();
        fromDatePicker.setValue(null);
        toDatePicker.setValue(null);
        loadInvoices();
    }

    @FXML
    private void onView() {
        Invoice selected = invoiceTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            Alerts.info("Please select an invoice.");
            return;
        }

        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/invoice_detail.fxml"));
            Parent view = loader.load();
            InvoiceDetailController detailController = loader.getController();
            detailController.showInvoice(selected.getId());

            AppNavigator.showDialog(view, "Invoice " + selected.getInvoiceNumber());
            loadInvoices();
        } catch (IOException e) {
            Alerts.error("Could not open the invoice: " + e.getMessage());
        }
    }

    private void loadInvoices() {
        try {
            invoiceTable.getItems().setAll(invoiceService.searchInvoices(
                    searchField.getText(), fromDatePicker.getValue(), toDatePicker.getValue()));
        } catch (SQLException e) {
            Alerts.error("Could not load invoices: " + e.getMessage());
        }
    }
}
