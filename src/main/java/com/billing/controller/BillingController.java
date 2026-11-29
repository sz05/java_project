package com.billing.controller;

import com.billing.model.BillTotals;
import com.billing.model.Customer;
import com.billing.model.DiscountType;
import com.billing.model.Invoice;
import com.billing.model.InvoiceItem;
import com.billing.model.Product;
import com.billing.service.BillCalculator;
import com.billing.service.BillingService;
import com.billing.service.CustomerService;
import com.billing.service.InventoryService;
import com.billing.util.Alerts;
import com.billing.util.MoneyUtils;
import com.billing.util.ValidationException;
import com.billing.util.ValidationUtils;
import javafx.fxml.FXML;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.RadioButton;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.ArrayList;

public class BillingController {

    @FXML
    private ComboBox<Customer> customerBox;
    @FXML
    private TextField skuField;
    @FXML
    private ComboBox<Product> productBox;
    @FXML
    private TextField quantityField;
    @FXML
    private TableView<InvoiceItem> itemTable;
    @FXML
    private RadioButton percentRadio;
    @FXML
    private RadioButton flatRadio;
    @FXML
    private TextField discountField;
    @FXML
    private CheckBox paidCheckBox;
    @FXML
    private Label errorLabel;
    @FXML
    private Label subtotalLabel;
    @FXML
    private Label discountLabel;
    @FXML
    private Label cgstLabel;
    @FXML
    private Label sgstLabel;
    @FXML
    private Label grandTotalLabel;

    private final BillingService billingService = new BillingService();
    private final CustomerService customerService = new CustomerService();
    private final InventoryService inventoryService = new InventoryService();
    private final Customer walkIn = new Customer();

    @FXML
    private void initialize() {
        walkIn.setName(BillingService.WALK_IN);
        discountField.textProperty().addListener((observable, oldText, newText) -> updateTotals());
        percentRadio.selectedProperty().addListener((observable, oldValue, newValue) -> updateTotals());
        loadData();
    }

    @FXML
    private void onSkuEntered() {
        String sku = skuField.getText().trim();
        for (Product product : productBox.getItems()) {
            if (sku.equalsIgnoreCase(product.getSku())) {
                productBox.setValue(product);
                quantityField.requestFocus();
                quantityField.selectAll();
                return;
            }
        }
        Alerts.error("No product found with SKU " + sku + ".");
    }

    @FXML
    private void onAddItem() {
        Product product = productBox.getValue();
        if (product == null) {
            Alerts.error("Please select a product.");
            return;
        }

        int quantity;
        try {
            quantity = ValidationUtils.parseWholeNumber(quantityField.getText(), "Quantity");
        } catch (ValidationException e) {
            Alerts.error(e.getMessage());
            return;
        }
        if (quantity <= 0) {
            Alerts.error("Quantity must be greater than zero.");
            return;
        }

        InvoiceItem existing = findItem(product.getId());
        int totalQuantity = existing == null ? quantity : existing.getQuantity() + quantity;
        if (totalQuantity > product.getStockQuantity()) {
            Alerts.error("Not enough stock for " + product.getName() + ". Only "
                    + product.getStockQuantity() + " units available.");
            return;
        }

        if (existing == null) {
            InvoiceItem item = new InvoiceItem();
            item.setProductId(product.getId());
            item.setProductName(product.getName());
            item.setSku(product.getSku());
            item.setUnitPrice(product.getSellingPrice());
            itemTable.getItems().add(item);
            existing = item;
        }
        existing.setQuantity(totalQuantity);
        existing.setLineTotal(BillCalculator.lineTotal(existing.getUnitPrice(), totalQuantity));
        itemTable.refresh();

        skuField.clear();
        productBox.setValue(null);
        quantityField.setText("1");
        updateTotals();
    }

    @FXML
    private void onRemoveItem() {
        InvoiceItem selected = itemTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            Alerts.info("Please select an item to remove.");
            return;
        }
        itemTable.getItems().remove(selected);
        updateTotals();
    }

    @FXML
    private void onClear() {
        itemTable.getItems().clear();
        customerBox.setValue(walkIn);
        discountField.setText("0");
        percentRadio.setSelected(true);
        paidCheckBox.setSelected(false);
        updateTotals();
    }

    @FXML
    private void onSave() {
        try {
            Customer customer = customerBox.getValue() == walkIn ? null : customerBox.getValue();
            Invoice invoice = billingService.createInvoice(customer, new ArrayList<>(itemTable.getItems()),
                    discountType(), discountValue(), paidCheckBox.isSelected());

            if (Alerts.confirm("Invoice " + invoice.getInvoiceNumber() + " saved.\n"
                    + "Grand total: Rs. " + MoneyUtils.format(invoice.getGrandTotal()) + "\n\n"
                    + "Do you want to save it as a PDF?")) {
                InvoiceDetailController.savePdf(invoice, itemTable.getScene().getWindow());
            }
            onClear();
            loadData();
        } catch (ValidationException e) {
            Alerts.error(e.getMessage());
        } catch (SQLException e) {
            Alerts.error("Database error: " + e.getMessage());
        }
    }

    private void updateTotals() {
        errorLabel.setText("");
        try {
            BillTotals totals = BillCalculator.calculate(itemTable.getItems(), discountType(), discountValue());
            subtotalLabel.setText(MoneyUtils.format(totals.getSubtotal()));
            discountLabel.setText("- " + MoneyUtils.format(totals.getDiscountAmount()));
            cgstLabel.setText(MoneyUtils.format(totals.getCgst()));
            sgstLabel.setText(MoneyUtils.format(totals.getSgst()));
            grandTotalLabel.setText("Rs. " + MoneyUtils.format(totals.getGrandTotal()));
        } catch (ValidationException e) {
            errorLabel.setText(e.getMessage());
        }
    }

    private DiscountType discountType() {
        return flatRadio.isSelected() ? DiscountType.FLAT : DiscountType.PERCENT;
    }

    private BigDecimal discountValue() throws ValidationException {
        BigDecimal value = ValidationUtils.parseAmount(discountField.getText(), "Discount");
        return value == null ? BigDecimal.ZERO : value;
    }

    private InvoiceItem findItem(int productId) {
        for (InvoiceItem item : itemTable.getItems()) {
            if (item.getProductId() == productId) {
                return item;
            }
        }
        return null;
    }

    private void loadData() {
        try {
            productBox.getItems().setAll(inventoryService.getActiveProducts());
            customerBox.getItems().setAll(walkIn);
            customerBox.getItems().addAll(customerService.searchCustomers(""));
            customerBox.setValue(walkIn);
        } catch (SQLException e) {
            Alerts.error("Could not load billing data: " + e.getMessage());
        }
    }
}
