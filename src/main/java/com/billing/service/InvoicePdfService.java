package com.billing.service;

import com.billing.app.ShopInfo;
import com.billing.model.Invoice;
import com.billing.model.InvoiceItem;
import com.billing.util.MoneyUtils;
import com.lowagie.text.Document;
import com.lowagie.text.DocumentException;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.Paragraph;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;

public class InvoicePdfService {

    private static final Font TITLE_FONT = new Font(Font.HELVETICA, 18, Font.BOLD);
    private static final Font BOLD_FONT = new Font(Font.HELVETICA, 11, Font.BOLD);
    private static final Font NORMAL_FONT = new Font(Font.HELVETICA, 10);

    public void export(Invoice invoice, File file) throws IOException {
        Document document = new Document();
        try (FileOutputStream output = new FileOutputStream(file)) {
            PdfWriter.getInstance(document, output);
            document.open();

            document.add(new Paragraph(ShopInfo.NAME, TITLE_FONT));
            document.add(new Paragraph(ShopInfo.ADDRESS, NORMAL_FONT));
            document.add(new Paragraph("Phone: " + ShopInfo.PHONE + "    GSTIN: " + ShopInfo.GSTIN, NORMAL_FONT));
            document.add(new Paragraph(" "));

            document.add(new Paragraph("TAX INVOICE", BOLD_FONT));
            document.add(new Paragraph("Invoice No: " + invoice.getInvoiceNumber(), NORMAL_FONT));
            document.add(new Paragraph("Date: " + invoice.getCreatedAt(), NORMAL_FONT));
            document.add(new Paragraph("Bill To: " + invoice.getCustomerName(), NORMAL_FONT));
            document.add(new Paragraph(" "));

            document.add(createItemTable(invoice));
            document.add(new Paragraph(" "));

            BigDecimal cgst = invoice.getGstAmount().divide(BigDecimal.valueOf(2), 2, RoundingMode.HALF_UP);
            BigDecimal sgst = invoice.getGstAmount().subtract(cgst);

            addTotalLine(document, "Subtotal: ", invoice.getSubtotal(), NORMAL_FONT);
            addTotalLine(document, "Discount: - ", invoice.getDiscountAmount(), NORMAL_FONT);
            addTotalLine(document, "Taxable Amount: ", invoice.getTaxableAmount(), NORMAL_FONT);
            addTotalLine(document, "CGST @ 9%: ", cgst, NORMAL_FONT);
            addTotalLine(document, "SGST @ 9%: ", sgst, NORMAL_FONT);
            addTotalLine(document, "Grand Total: Rs. ", invoice.getGrandTotal(), BOLD_FONT);
            document.add(new Paragraph(" "));

            document.add(new Paragraph("Payment Status: " + invoice.getPaymentStatus(), BOLD_FONT));
            if (invoice.isCancelled()) {
                document.add(new Paragraph("THIS INVOICE IS CANCELLED", BOLD_FONT));
            }
            document.add(new Paragraph(" "));
            document.add(new Paragraph("Thank you for shopping with us!", NORMAL_FONT));

            document.close();
        } catch (DocumentException e) {
            throw new IOException("Could not create PDF: " + e.getMessage());
        }
    }

    private PdfPTable createItemTable(Invoice invoice) {
        PdfPTable table = new PdfPTable(6);
        table.setWidthPercentage(100);

        table.addCell("#");
        table.addCell("Item");
        table.addCell("SKU");
        table.addCell("Qty");
        table.addCell("Rate");
        table.addCell("Amount");

        int number = 1;
        for (InvoiceItem item : invoice.getItems()) {
            table.addCell(String.valueOf(number));
            table.addCell(item.getProductName());
            table.addCell(item.getSku() == null ? "" : item.getSku());
            table.addCell(String.valueOf(item.getQuantity()));
            table.addCell(MoneyUtils.format(item.getUnitPrice()));
            table.addCell(MoneyUtils.format(item.getLineTotal()));
            number++;
        }
        return table;
    }

    private void addTotalLine(Document document, String label, BigDecimal amount, Font font) throws DocumentException {
        Paragraph line = new Paragraph(label + MoneyUtils.format(amount), font);
        line.setAlignment(Element.ALIGN_RIGHT);
        document.add(line);
    }
}
