package com.billing.service;

import com.billing.dao.InvoiceDAO;
import com.billing.dao.InvoiceItemDAO;
import com.billing.database.DBConnection;
import com.billing.model.Invoice;
import com.billing.model.InvoiceItem;
import com.billing.model.TransactionType;
import com.billing.util.TimeUtils;
import com.billing.util.ValidationException;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

public class InvoiceService {

    private final InvoiceDAO invoiceDAO = new InvoiceDAO();
    private final InvoiceItemDAO invoiceItemDAO = new InvoiceItemDAO();
    private final InventoryService inventoryService = new InventoryService();

    public List<Invoice> searchInvoices(String keyword, LocalDate from, LocalDate to) throws SQLException {
        String fromDate = from == null ? null : from.toString();
        String toDate = to == null ? null : to.toString();
        return invoiceDAO.search(keyword, fromDate, toDate);
    }

    public Invoice getInvoice(int invoiceId) throws SQLException {
        try (Connection connection = DBConnection.getConnection()) {
            Invoice invoice = invoiceDAO.findById(connection, invoiceId);
            if (invoice != null) {
                invoice.setItems(invoiceItemDAO.findByInvoice(connection, invoiceId));
            }
            return invoice;
        }
    }

    public void setPaid(Invoice invoice, boolean paid) throws ValidationException, SQLException {
        if (invoice.isCancelled()) {
            throw new ValidationException("A cancelled invoice cannot be changed.");
        }
        invoiceDAO.setPaid(invoice.getId(), paid);
    }

    public void cancelInvoice(int invoiceId) throws ValidationException, SQLException {
        try (Connection connection = DBConnection.getConnection()) {
            connection.setAutoCommit(false);
            try {
                Invoice invoice = invoiceDAO.findById(connection, invoiceId);
                if (invoice == null) {
                    throw new ValidationException("Invoice not found.");
                }
                if (invoice.isCancelled()) {
                    throw new ValidationException("This invoice is already cancelled.");
                }

                for (InvoiceItem item : invoiceItemDAO.findByInvoice(connection, invoiceId)) {
                    inventoryService.applyStockChange(connection, item.getProductId(), item.getQuantity(),
                            TransactionType.RETURN, "Cancelled " + invoice.getInvoiceNumber(), invoiceId, null);
                }
                invoiceDAO.markCancelled(connection, invoiceId, TimeUtils.now());

                connection.commit();
            } catch (SQLException | ValidationException e) {
                connection.rollback();
                throw e;
            }
        }
    }
}
