
package com.inventory.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

// PURCHASE HISTORY MODEL

public class Purchase {

    private final int id;
    private final int productId;
    private final int supplierId;
    private final int quantity;
    private final BigDecimal totalCost;
    private final LocalDateTime purchasedAt;

    public Purchase(int id, int productId, int supplierId,
                    int quantity, BigDecimal totalCost,
                    LocalDateTime purchasedAt) {

        this.id = id;
        this.productId = productId;
        this.supplierId = supplierId;
        this.quantity = quantity;
        this.totalCost = totalCost;
        this.purchasedAt = purchasedAt;
    }

    @Override
    public String toString() {

        return "Purchase #" + id +
                " | Product ID=" + productId +
                " | Supplier ID=" + supplierId +
                " | Quantity=" + quantity +
                " | Cost=" + totalCost +
                " | Date=" + purchasedAt;
    }
}
