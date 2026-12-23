
package com.inventory.model;

import java.time.LocalDateTime;

// STOCK MOVEMENT HISTORY / AUDIT TRAIL

public class StockMovement {

    private final int productId;
    private final String movementType;
    private final int quantity;
    private final String note;
    private final LocalDateTime time;

    public StockMovement(int productId, String movementType,
                         int quantity, String note) {

        this.productId = productId;
        this.movementType = movementType;
        this.quantity = quantity;
        this.note = note;
        this.time = LocalDateTime.now();
    }

    @Override
    public String toString() {

        return time +
                " | Product ID=" + productId +
                " | Type=" + movementType +
                " | Quantity=" + quantity +
                " | Note=" + note;
    }
}
