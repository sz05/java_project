package com.billing.service;

import com.billing.database.DBConnection;
import com.billing.database.DatabaseInitializer;
import com.billing.model.Product;
import com.billing.util.ValidationException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.math.BigDecimal;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ProductServiceTest {

    @TempDir
    Path tempDir;

    private final ProductService productService = new ProductService();

    @BeforeEach
    void setUp() throws Exception {
        DBConnection.setDatabaseUrl("jdbc:sqlite:" + tempDir.resolve("test.db"));
        DatabaseInitializer.initialize();
    }

    @Test
    void blankNameIsRejected() {
        Product product = newProduct(" ", "100", 0);
        assertThrows(ValidationException.class, () -> productService.addProduct(product, null));
    }

    @Test
    void negativeValuesAreRejected() {
        assertThrows(ValidationException.class, () -> productService.addProduct(newProduct("Pen", "-1", 0), null));
        assertThrows(ValidationException.class, () -> productService.addProduct(newProduct("Pen", "10", -5), null));
    }

    @Test
    void duplicateSkuIsRejected() throws Exception {
        Product first = newProduct("Pen", "10", 0);
        first.setSku("PEN-1");
        productService.addProduct(first, null);

        Product second = newProduct("Blue Pen", "12", 0);
        second.setSku("pen-1");
        assertThrows(ValidationException.class, () -> productService.addProduct(second, null));
    }

    @Test
    void searchIsCaseInsensitiveAndFiltersByCategory() throws Exception {
        productService.addProduct(newProduct("Logitech Mouse", "400", 0), "Accessories");
        productService.addProduct(newProduct("Notebook", "50", 0), "Stationery");

        assertEquals(1, productService.searchProducts("MOUSE", null).size());
        assertEquals(2, productService.searchProducts("", null).size());

        int stationeryId = productService.getCategories().get(1).getId();
        assertEquals("Notebook", productService.searchProducts("", stationeryId).get(0).getName());
    }

    @Test
    void productWithStockHistoryCannotBeDeleted() throws Exception {
        Product product = newProduct("Keyboard", "900", 10);
        productService.addProduct(product, null);

        assertThrows(ValidationException.class, () -> productService.deleteProduct(product.getId()));

        productService.deactivateProduct(product.getId());
        assertFalse(productService.searchProducts("Keyboard", null).get(0).isActive());
    }

    @Test
    void productWithoutHistoryCanBeDeleted() throws Exception {
        Product product = newProduct("Cable", "150", 0);
        productService.addProduct(product, null);

        productService.deleteProduct(product.getId());
        assertEquals(0, productService.searchProducts("Cable", null).size());
    }

    private Product newProduct(String name, String price, int stock) {
        Product product = new Product();
        product.setName(name);
        product.setSellingPrice(new BigDecimal(price));
        product.setStockQuantity(stock);
        return product;
    }
}
