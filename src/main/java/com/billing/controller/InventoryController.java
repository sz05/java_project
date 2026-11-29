package com.billing.controller;

import com.billing.app.AppNavigator;
import com.billing.model.Product;
import com.billing.model.StockTransaction;
import com.billing.service.InventoryService;
import com.billing.util.Alerts;
import com.billing.util.TableStyles;
import com.billing.util.ValidationException;
import com.billing.util.ValidationUtils;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.RadioButton;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.stage.FileChooser;

import java.io.File;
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
    private HBox billBox;
    @FXML
    private Label billLabel;
    @FXML
    private TableView<StockTransaction> historyTable;
    @FXML
    private TableColumn<StockTransaction, String> billColumn;

    private final InventoryService inventoryService = new InventoryService();
    private File billImage;

    @FXML
    private void initialize() {
        TableStyles.highlightLowStock(stockTable);
        stockTable.getSelectionModel().selectedItemProperty().addListener(
                (observable, oldProduct, newProduct) -> productBox.setValue(newProduct));
        inwardRadio.selectedProperty().addListener((observable, oldValue, inward) -> {
            billBox.setDisable(!inward);
            if (!inward) {
                onRemoveBill();
            }
        });
        setUpBillColumn();
        loadData();
    }

    @FXML
    private void onAttachBill() {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Choose bill photo");
        chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("Images", "*.jpg", "*.jpeg", "*.png"));
        File file = chooser.showOpenDialog(billLabel.getScene().getWindow());
        if (file != null) {
            billImage = file;
            billLabel.setText(file.getName());
        }
    }

    @FXML
    private void onRemoveBill() {
        billImage = null;
        billLabel.setText("No bill attached");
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
                inventoryService.stockInward(product.getId(), quantity, noteField.getText(), billImage);
            } else {
                inventoryService.stockOutward(product.getId(), quantity, noteField.getText());
            }
            quantityField.clear();
            noteField.clear();
            onRemoveBill();
            loadData();
        } catch (ValidationException e) {
            Alerts.error(e.getMessage());
        } catch (SQLException e) {
            Alerts.error("Database error: " + e.getMessage());
        }
    }

    private void setUpBillColumn() {
        billColumn.setCellFactory(column -> new TableCell<>() {
            private final Button viewButton = new Button("View");

            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                StockTransaction transaction = empty ? null : getTableRow().getItem();
                if (transaction == null || transaction.getBillImagePath() == null) {
                    setGraphic(null);
                    return;
                }
                viewButton.setOnAction(event -> AppNavigator.showImage(transaction.getBillImagePath(),
                        "Bill - " + transaction.getProductName()));
                setGraphic(viewButton);
            }
        });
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
