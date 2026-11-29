package com.billing.service;

import com.billing.model.BillTotals;
import com.billing.model.DiscountType;
import com.billing.model.InvoiceItem;
import com.billing.util.ValidationException;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

public class BillCalculator {

    public static final int GST_RATE = 18;

    private static final BigDecimal HUNDRED = new BigDecimal("100");

    public static BigDecimal lineTotal(BigDecimal unitPrice, int quantity) {
        return unitPrice.multiply(BigDecimal.valueOf(quantity)).setScale(2, RoundingMode.HALF_UP);
    }

    public static BillTotals calculate(List<InvoiceItem> items, DiscountType discountType, BigDecimal discountValue)
            throws ValidationException {
        BigDecimal subtotal = BigDecimal.ZERO.setScale(2);
        for (InvoiceItem item : items) {
            subtotal = subtotal.add(lineTotal(item.getUnitPrice(), item.getQuantity()));
        }

        if (discountValue == null) {
            discountValue = BigDecimal.ZERO;
        }
        if (discountValue.compareTo(BigDecimal.ZERO) < 0) {
            throw new ValidationException("Discount cannot be negative.");
        }

        BigDecimal discount;
        if (discountType == DiscountType.PERCENT) {
            if (discountValue.compareTo(HUNDRED) > 0) {
                throw new ValidationException("Discount cannot be more than 100%.");
            }
            discount = subtotal.multiply(discountValue).divide(HUNDRED, 2, RoundingMode.HALF_UP);
        } else {
            discount = discountValue.setScale(2, RoundingMode.HALF_UP);
        }
        if (discount.compareTo(subtotal) > 0) {
            throw new ValidationException("Discount cannot be more than the subtotal.");
        }

        BigDecimal taxable = subtotal.subtract(discount);
        BigDecimal gst = taxable.multiply(BigDecimal.valueOf(GST_RATE)).divide(HUNDRED, 2, RoundingMode.HALF_UP);
        BigDecimal cgst = gst.divide(BigDecimal.valueOf(2), 2, RoundingMode.HALF_UP);
        BigDecimal sgst = gst.subtract(cgst);

        BillTotals totals = new BillTotals();
        totals.setSubtotal(subtotal);
        totals.setDiscountAmount(discount);
        totals.setTaxableAmount(taxable);
        totals.setGstAmount(gst);
        totals.setCgst(cgst);
        totals.setSgst(sgst);
        totals.setGrandTotal(taxable.add(gst));
        return totals;
    }
}
