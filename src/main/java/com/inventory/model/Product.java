
package com.inventory.model;

import java.math.BigDecimal;

// OOP: Product represents a real-world grocery product.
// ENCAPSULATION: Private variables protect product data.

public class Product {

    private final int id;
    private String name;
    private String category;
    private BigDecimal purchasePrice;
    private BigDecimal sellingPrice;
    private int quantity;
    private int minimumStock;

    // CONSTRUCTOR: Initializes a product object.

    public Product(int id, String name, String category,
                   BigDecimal purchasePrice, BigDecimal sellingPrice,
                   int quantity, int minimumStock) {

        if (id <= 0)
            throw new IllegalArgumentException("Invalid product ID");

        if (name == null || name.isBlank())
            throw new IllegalArgumentException("Product name required");

        if (category == null || category.isBlank())
            throw new IllegalArgumentException("Category required");

        if (purchasePrice == null || purchasePrice.signum() < 0)
            throw new IllegalArgumentException("Invalid purchase price");

        if (sellingPrice == null || sellingPrice.signum() < 0)
            throw new IllegalArgumentException("Invalid selling price");

        if (quantity < 0 || minimumStock < 0)
            throw new IllegalArgumentException("Invalid quantity");

        this.id = id;
        this.name = name.trim();
        this.category = category.trim();
        this.purchasePrice = purchasePrice;
        this.sellingPrice = sellingPrice;
        this.quantity = quantity;
        this.minimumStock = minimumStock;
    }

    // GETTERS

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getCategory() {
        return category;
    }

    public BigDecimal getPurchasePrice() {
        return purchasePrice;
    }

    public BigDecimal getSellingPrice() {
        return sellingPrice;
    }

    public int getQuantity() {
        return quantity;
    }

    public int getMinimumStock() {
        return minimumStock;
    }

    // UPDATE PRODUCT DETAILS

    public void updateDetails(String name, String category,
                              BigDecimal purchasePrice,
                              BigDecimal sellingPrice,
                              int minimumStock) {

        if (name == null || name.isBlank())
            throw new IllegalArgumentException("Name required");

        if (category == null || category.isBlank())
            throw new IllegalArgumentException("Category required");

        if (purchasePrice == null || purchasePrice.signum() < 0 ||
                sellingPrice == null || sellingPrice.signum() < 0 ||
                minimumStock < 0) {
            throw new IllegalArgumentException("Invalid product details");
        }

        this.name = name.trim();
        this.category = category.trim();
        this.purchasePrice = purchasePrice;
        this.sellingPrice = sellingPrice;
        this.minimumStock = minimumStock;
    }

    // ADD STOCK

    public void addStock(int amount) {

        if (amount <= 0)
            throw new IllegalArgumentException("Amount must be positive");

        quantity += amount;
    }

    // REMOVE STOCK AFTER SALE

    public void removeStock(int amount) {

        if (amount <= 0)
            throw new IllegalArgumentException("Invalid sale quantity");

        if (amount > quantity)
            throw new IllegalStateException("Insufficient stock");

        quantity -= amount;
    }

    // LOW STOCK CONDITION

    public boolean isLowStock() {
        return quantity <= minimumStock;
    }

    // DISPLAY PRODUCT

    @Override
    public String toString() {

        return "ID=" + id +
                " | Name=" + name +
                " | Category=" + category +
                " | Purchase Price=" + purchasePrice +
                " | Selling Price=" + sellingPrice +
                " | Quantity=" + quantity +
                " | Minimum Stock=" + minimumStock;
    }
}
