
package com.inventory.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

// SALES TRANSACTION MODEL

public class Sale {

    private final int id;
    private final int productId;
    private final int quantity;
    private final BigDecimal revenue;
    private final BigDecimal estimatedProfit;
    private final LocalDateTime soldAt;

    public Sale(int id, int productId, int quantity,
                BigDecimal revenue, BigDecimal estimatedProfit,
                LocalDateTime soldAt) {

        this.id = id;
        this.productId = productId;
        this.quantity = quantity;
        this.revenue = revenue;
        this.estimatedProfit = estimatedProfit;
        this.soldAt = soldAt;
    }

    public int getId() {
        return id;
    }

    public int getProductId() {
        return productId;
    }

    public int getQuantity() {
        return quantity;
    }

    public BigDecimal getRevenue() {
        return revenue;
    }

    public BigDecimal getEstimatedProfit() {
        return estimatedProfit;
    }

    public LocalDateTime getSoldAt() {
        return soldAt;
    }

    @Override
    public String toString() {

        return "Sale #" + id +
                " | Product ID=" + productId +
                " | Quantity=" + quantity +
                " | Revenue=" + revenue +
                " | Estimated Profit=" + estimatedProfit +
                " | Date=" + soldAt;
    }
}
