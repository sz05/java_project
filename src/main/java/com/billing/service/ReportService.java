package com.billing.service;

import com.billing.dao.ReportDAO;
import com.billing.model.ProductSales;
import com.billing.util.ValidationException;

import java.io.File;
import java.io.IOException;
import java.io.PrintWriter;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

public class ReportService {

    private final ReportDAO reportDAO = new ReportDAO();

    public List<ProductSales> topProducts(LocalDate from, LocalDate to) throws ValidationException, SQLException {
        if (from == null || to == null) {
            throw new ValidationException("Please choose both dates.");
        }
        if (from.isAfter(to)) {
            throw new ValidationException("From date cannot be after To date.");
        }
        return reportDAO.topProducts(from.toString(), to.toString());
    }

    public void exportCsv(List<ProductSales> rows, File file) throws IOException {
        try (PrintWriter writer = new PrintWriter(file, "UTF-8")) {
            writer.println("Rank,Product,SKU,Quantity Sold,Revenue");
            for (ProductSales row : rows) {
                writer.println(row.getRank() + ","
                        + csv(row.getProductName()) + ","
                        + csv(row.getSku()) + ","
                        + row.getQuantitySold() + ","
                        + row.getRevenue().toPlainString());
            }
        }
    }

    private String csv(String value) {
        if (value == null) {
            return "";
        }
        if (value.contains(",") || value.contains("\"")) {
            return "\"" + value.replace("\"", "\"\"") + "\"";
        }
        return value;
    }
}
