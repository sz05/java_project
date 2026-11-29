package com.billing.service;

import com.billing.dao.InvoiceDAO;
import com.billing.dao.InvoiceItemDAO;
import com.billing.dao.ProductDAO;
import com.billing.database.DBConnection;
import com.billing.model.BillTotals;
import com.billing.model.Customer;
import com.billing.model.DiscountType;
import com.billing.model.Invoice;
import com.billing.model.InvoiceItem;
import com.billing.model.InvoiceStatus;
import com.billing.model.Product;
import com.billing.model.TransactionType;
import com.billing.util.TimeUtils;
import com.billing.util.ValidationException;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

public class BillingService {

    public static final String WALK_IN = "Walk-in Customer";

    private final ProductDAO productDAO = new ProductDAO();
    private final InvoiceDAO invoiceDAO = new InvoiceDAO();
    private final InvoiceItemDAO invoiceItemDAO = new InvoiceItemDAO();
    private final InventoryService inventoryService = new InventoryService();

    public Invoice createInvoice(Customer customer, List<InvoiceItem> items, DiscountType discountType,
                                 BigDecimal discountValue, boolean paid) throws ValidationException, SQLException {
        if (items.isEmpty()) {
            throw new ValidationException("Please add at least one product to the bill.");
        }

        try (Connection connection = DBConnection.getConnection()) {
            connection.setAutoCommit(false);
            try {
                for (InvoiceItem item : items) {
                    if (item.getQuantity() <= 0) {
                        throw new ValidationException("Quantity must be greater than zero.");
                    }
                    Product product = productDAO.findById(connection, item.getProductId());
                    if (product == null || !product.isActive()) {
                        throw new ValidationException(item.getProductName() + " is not available.");
                    }
                    if (product.getStockQuantity() < item.getQuantity()) {
                        throw new ValidationException("Not enough stock for " + product.getName()
                                + " (" + product.getStockQuantity() + " left).");
                    }
                    item.setProductName(product.getName());
                    item.setSku(product.getSku());
                    item.setUnitPrice(product.getSellingPrice());
                    item.setLineTotal(BillCalculator.lineTotal(product.getSellingPrice(), item.getQuantity()));
                }

                BillTotals totals = BillCalculator.calculate(items, discountType, discountValue);

                int year = TimeUtils.currentYear();
                int sequence = invoiceDAO.nextSequence(connection, year);

                Invoice invoice = new Invoice();
                invoice.setInvoiceNumber(String.format("INV-%d-%04d", year, sequence));
                invoice.setInvoiceYear(year);
                invoice.setYearSequence(sequence);
                if (customer == null) {
                    invoice.setCustomerName(WALK_IN);
                } else {
                    invoice.setCustomerId(customer.getId());
                    invoice.setCustomerName(customer.getName());
                }
                invoice.setSubtotal(totals.getSubtotal());
                invoice.setDiscountType(discountType);
                invoice.setDiscountValue(discountValue == null ? BigDecimal.ZERO : discountValue);
                invoice.setDiscountAmount(totals.getDiscountAmount());
                invoice.setTaxableAmount(totals.getTaxableAmount());
                invoice.setGstRate(BillCalculator.GST_RATE);
                invoice.setGstAmount(totals.getGstAmount());
                invoice.setGrandTotal(totals.getGrandTotal());
                invoice.setPaid(paid);
                invoice.setStatus(InvoiceStatus.ACTIVE);
                invoice.setCreatedAt(TimeUtils.now());
                invoice.setItems(items);

                int invoiceId = invoiceDAO.insert(connection, invoice);
                invoice.setId(invoiceId);

                for (InvoiceItem item : items) {
                    item.setInvoiceId(invoiceId);
                    invoiceItemDAO.insert(connection, item);
                    inventoryService.applyStockChange(connection, item.getProductId(), -item.getQuantity(),
                            TransactionType.SALE, "Invoice " + invoice.getInvoiceNumber(), invoiceId, null);
                }

                connection.commit();
                return invoice;
            } catch (SQLException | ValidationException e) {
                connection.rollback();
                throw e;
            }
        }
    }
}
