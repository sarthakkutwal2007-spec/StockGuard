package com.inventory.model;

import java.time.LocalDate;

// BATCH-WISE EXPIRY MANAGEMENT

public class ProductBatch {

    private final String batchCode;
    private final int productId;
    private int quantity;
    private final LocalDate expiryDate;

    public ProductBatch(String batchCode, int productId,
                        int quantity, LocalDate expiryDate) {

        if (batchCode == null || batchCode.isBlank())
            throw new IllegalArgumentException("Batch code required");

        if (productId <= 0 || quantity <= 0)
            throw new IllegalArgumentException("Invalid batch details");

        if (expiryDate == null)
            throw new IllegalArgumentException("Expiry date required");

        this.batchCode = batchCode;
        this.productId = productId;
        this.quantity = quantity;
        this.expiryDate = expiryDate;
    }

    public String getBatchCode() {
        return batchCode;
    }

    public int getProductId() {
        return productId;
    }

    public int getQuantity() {
        return quantity;
    }

    public LocalDate getExpiryDate() {
        return expiryDate;
    }

    // Reduce batch quantity

    public void removeQuantity(int amount) {

        if (amount <= 0 || amount > quantity)
            throw new IllegalArgumentException("Invalid quantity");

        quantity -= amount;
    }

    // Check expired products

    public boolean isExpired() {
        return expiryDate.isBefore(LocalDate.now());
    }

    // Check products expiring soon

    public boolean isNearExpiry(int days) {

        LocalDate today = LocalDate.now();

        return !isExpired()
                && !expiryDate.isAfter(today.plusDays(days));
    }

    @Override
    public String toString() {

        return batchCode +
                " | Product ID=" + productId +
                " | Quantity=" + quantity +
                " | Expiry=" + expiryDate +
                (isExpired() ? " | EXPIRED" : "");
    }
}

