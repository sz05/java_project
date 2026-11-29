package com.billing.util;

import com.billing.model.Product;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;

public class TableStyles {

    public static void highlightLowStock(TableView<Product> table) {
        table.setRowFactory(view -> new TableRow<>() {
            @Override
            protected void updateItem(Product product, boolean empty) {
                super.updateItem(product, empty);
                getStyleClass().remove("low-stock");
                if (!empty && product != null && product.isLowStock()) {
                    getStyleClass().add("low-stock");
                }
            }
        });
    }
}
