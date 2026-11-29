package com.billing.controller;

import com.billing.model.ProductSales;
import com.billing.service.ReportService;
import com.billing.util.Alerts;
import com.billing.util.ValidationException;
import javafx.fxml.FXML;
import javafx.scene.control.DatePicker;
import javafx.scene.control.TableView;
import javafx.stage.FileChooser;

import java.io.File;
import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDate;

public class ReportController {

    @FXML
    private DatePicker fromDatePicker;
    @FXML
    private DatePicker toDatePicker;
    @FXML
    private TableView<ProductSales> reportTable;

    private final ReportService reportService = new ReportService();

    @FXML
    private void initialize() {
        LocalDate today = LocalDate.now();
        fromDatePicker.setValue(today.withDayOfMonth(1));
        toDatePicker.setValue(today);
        onShow();
    }

    @FXML
    private void onShow() {
        try {
            reportTable.getItems().setAll(reportService.topProducts(fromDatePicker.getValue(), toDatePicker.getValue()));
        } catch (ValidationException e) {
            Alerts.error(e.getMessage());
        } catch (SQLException e) {
            Alerts.error("Could not load the report: " + e.getMessage());
        }
    }

    @FXML
    private void onExport() {
        if (reportTable.getItems().isEmpty()) {
            Alerts.info("There is nothing to export.");
            return;
        }

        FileChooser chooser = new FileChooser();
        chooser.setTitle("Save report as CSV");
        chooser.setInitialFileName("top_products.csv");
        chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("CSV files", "*.csv"));
        File file = chooser.showSaveDialog(reportTable.getScene().getWindow());
        if (file == null) {
            return;
        }

        try {
            reportService.exportCsv(reportTable.getItems(), file);
            Alerts.info("Report saved to " + file.getAbsolutePath());
        } catch (IOException e) {
            Alerts.error("Could not save the report: " + e.getMessage());
        }
    }
}
