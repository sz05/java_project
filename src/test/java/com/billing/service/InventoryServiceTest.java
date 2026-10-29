package com.billing.service;

import com.billing.database.DBConnection;
import com.billing.database.DatabaseInitializer;
import com.billing.model.Product;
import com.billing.model.StockTransaction;
import com.billing.model.TransactionType;
import com.billing.util.ValidationException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.math.BigDecimal;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class InventoryServiceTest {

    @TempDir
    Path tempDir;

    private final ProductService productService = new ProductService();
    private final InventoryService inventoryService = new InventoryService();
    private Product mouse;

    @BeforeEach
    void setUp() throws Exception {
        DBConnection.setDatabaseUrl("jdbc:sqlite:" + tempDir.resolve("test.db"));
        DatabaseInitializer.initialize();

        mouse = new Product();
        mouse.setName("Logitech Mouse");
        mouse.setSellingPrice(new BigDecimal("400"));
        mouse.setStockQuantity(50);
        productService.addProduct(mouse, "Accessories");
    }

    @Test
    void openingStockIsRecorded() throws Exception {
        assertEquals(50, currentStock());

        List<StockTransaction> history = inventoryService.getHistory();
        assertEquals(1, history.size());
        assertEquals(TransactionType.OPENING, history.get(0).getType());
        assertEquals(50, history.get(0).getStockAfter());
    }

    @Test
    void inwardAndOutwardUpdateStock() throws Exception {
        inventoryService.stockInward(mouse.getId(), 20, "New delivery");
        assertEquals(70, currentStock());

        inventoryService.stockOutward(mouse.getId(), 5, "Damaged");
        assertEquals(65, currentStock());

        List<StockTransaction> history = inventoryService.getHistory();
        assertEquals(3, history.size());
        assertEquals(TransactionType.OUTWARD, history.get(0).getType());
        assertEquals(-5, history.get(0).getQuantityChange());
        assertEquals(70, history.get(0).getStockBefore());
    }

    @Test
    void outwardMoreThanStockIsRejected() throws Exception {
        assertThrows(ValidationException.class, () -> inventoryService.stockOutward(mouse.getId(), 51, null));

        assertEquals(50, currentStock());
        assertEquals(1, inventoryService.getHistory().size());
    }

    @Test
    void zeroOrNegativeQuantityIsRejected() {
        assertThrows(ValidationException.class, () -> inventoryService.stockInward(mouse.getId(), 0, null));
        assertThrows(ValidationException.class, () -> inventoryService.stockOutward(mouse.getId(), -3, null));
    }

    private int currentStock() throws Exception {
        return inventoryService.getActiveProducts().get(0).getStockQuantity();
    }
}
