package com.billing.controller;

import com.billing.model.Invoice;
import com.billing.model.InvoiceItem;
import com.billing.service.InvoicePdfService;
import com.billing.service.InvoiceService;
import com.billing.util.Alerts;
import com.billing.util.MoneyUtils;
import com.billing.util.ValidationException;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableView;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import javafx.stage.Window;

import java.io.File;
import java.io.IOException;
import java.sql.SQLException;

public class InvoiceDetailController {

    @FXML
    private Label numberLabel;
    @FXML
    private Label dateLabel;
    @FXML
    private Label customerLabel;
    @FXML
    private Label statusLabel;
    @FXML
    private TableView<InvoiceItem> itemTable;
    @FXML
    private Label subtotalLabel;
    @FXML
    private Label discountLabel;
    @FXML
    private Label gstLabel;
    @FXML
    private Label grandTotalLabel;
    @FXML
    private Button paidButton;
    @FXML
    private Button cancelInvoiceButton;

    private final InvoiceService invoiceService = new InvoiceService();
    private Invoice invoice;

    public void showInvoice(int invoiceId) {
        try {
            invoice = invoiceService.getInvoice(invoiceId);
        } catch (SQLException e) {
            Alerts.error("Could not load the invoice: " + e.getMessage());
            return;
        }

        numberLabel.setText("Invoice " + invoice.getInvoiceNumber());
        dateLabel.setText("Date: " + invoice.getCreatedAt());
        customerLabel.setText("Customer: " + invoice.getCustomerName());
        itemTable.getItems().setAll(invoice.getItems());
        subtotalLabel.setText(MoneyUtils.format(invoice.getSubtotal()));
        discountLabel.setText("- " + MoneyUtils.format(invoice.getDiscountAmount()));
        gstLabel.setText(MoneyUtils.format(invoice.getGstAmount()));
        grandTotalLabel.setText("Rs. " + MoneyUtils.format(invoice.getGrandTotal()));

        if (invoice.isCancelled()) {
            statusLabel.setText("Status: CANCELLED on " + invoice.getCancelledAt());
            paidButton.setDisable(true);
            cancelInvoiceButton.setDisable(true);
        } else {
            statusLabel.setText("Status: " + invoice.getPaymentStatus());
        }
        paidButton.setText(invoice.isPaid() ? "Mark as Unpaid" : "Mark as Paid");
    }

    @FXML
    private void onTogglePaid() {
        try {
            invoiceService.setPaid(invoice, !invoice.isPaid());
            showInvoice(invoice.getId());
        } catch (ValidationException e) {
            Alerts.error(e.getMessage());
        } catch (SQLException e) {
            Alerts.error("Database error: " + e.getMessage());
        }
    }

    @FXML
    private void onCancelInvoice() {
        if (!Alerts.confirm("Cancel invoice " + invoice.getInvoiceNumber() + "?\n"
                + "The stock of all its products will be added back.")) {
            return;
        }

        try {
            invoiceService.cancelInvoice(invoice.getId());
            showInvoice(invoice.getId());
        } catch (ValidationException e) {
            Alerts.error(e.getMessage());
        } catch (SQLException e) {
            Alerts.error("Database error: " + e.getMessage());
        }
    }

    @FXML
    private void onSavePdf() {
        savePdf(invoice, numberLabel.getScene().getWindow());
    }

    @FXML
    private void onClose() {
        Stage stage = (Stage) numberLabel.getScene().getWindow();
        stage.close();
    }

    public static void savePdf(Invoice invoice, Window window) {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Save invoice as PDF");
        chooser.setInitialFileName(invoice.getInvoiceNumber() + ".pdf");
        chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("PDF files", "*.pdf"));
        File file = chooser.showSaveDialog(window);
        if (file == null) {
            return;
        }

        try {
            new InvoicePdfService().export(invoice, file);
            Alerts.info("PDF saved to " + file.getAbsolutePath());
        } catch (IOException e) {
            Alerts.error(e.getMessage());
        }
    }
}
