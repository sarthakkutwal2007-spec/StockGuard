
package com.inventory.service;

import com.inventory.model.*;
import com.inventory.repository.GenericRepository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

// SERVICE LAYER:
// All main business operations are managed here.

public class InventoryService {

    // GENERICS + METHOD REFERENCE

    private final GenericRepository<Product> products =
            new GenericRepository<>(Product::getId);

    private final GenericRepository<Supplier> suppliers =
            new GenericRepository<>(Supplier::getId);

    // COLLECTIONS

    private final List<ProductBatch> batches = new ArrayList<>();
    private final List<Sale> sales = new ArrayList<>();
    private final List<Purchase> purchases = new ArrayList<>();
    private final List<StockMovement> movements = new ArrayList<>();

    private int nextSaleId = 1;
    private int nextPurchaseId = 1;

    // ==================================
    // PRODUCT MANAGEMENT
    // ==================================

    public void addProduct(Product product) {

        if (!products.save(product)) {
            throw new IllegalArgumentException(
                    "Product ID already exists."
            );
        }
    }

    public Collection<Product> getAllProducts() {
        return products.findAll();
    }

    public Product getProduct(int id) {

        return products.findById(id)
                .orElseThrow(() ->
                        new NoSuchElementException(
                                "Product not found: " + id
                        ));
    }

    // STREAMS + LAMBDA: SEARCH PRODUCT

    public List<Product> searchProducts(String keyword) {

        String search = keyword.toLowerCase(Locale.ROOT);

        return products.findAll()
                .stream()
                .filter(p ->
                        p.getName().toLowerCase(Locale.ROOT).contains(search)
                                ||
                                p.getCategory().toLowerCase(Locale.ROOT).contains(search)
                )
                .collect(Collectors.toList());
    }

    // UPDATE PRODUCT

    public void updateProduct(
            int id,
            String name,
            String category,
            BigDecimal cost,
            BigDecimal price,
            int minimumStock) {

        getProduct(id).updateDetails(
                name, category, cost, price, minimumStock
        );
    }

    // DELETE PRODUCT

    public void deleteProduct(int id) {

        if (!products.deleteById(id)) {
            throw new NoSuchElementException(
                    "Product not found: " + id
            );
        }
    }

    // ==================================
    // SUPPLIER MANAGEMENT
    // ==================================

    public void addSupplier(Supplier supplier) {

        if (!suppliers.save(supplier)) {
            throw new IllegalArgumentException(
                    "Supplier ID already exists."
            );
        }
    }

    public Collection<Supplier> getAllSuppliers() {
        return suppliers.findAll();
    }

    // ==================================
    // PURCHASE MANAGEMENT
    // ==================================

    public void purchaseStock(
            int productId,
            int supplierId,
            int quantity,
            String batchCode,
            LocalDate expiryDate) {

        Product product = getProduct(productId);

        Supplier supplier = suppliers.findById(supplierId)
                .orElseThrow(() ->
                        new NoSuchElementException(
                                "Supplier not found: " + supplierId
                        ));

        if (quantity <= 0) {
            throw new IllegalArgumentException(
                    "Quantity must be positive."
            );
        }

        // Increase product stock.

        product.addStock(quantity);

        BigDecimal total = product.getPurchasePrice()
                .multiply(BigDecimal.valueOf(quantity));

        // Record purchase.

        purchases.add(
                new Purchase(
                        nextPurchaseId++,
                        productId,
                        supplier.getId(),
                        quantity,
                        total,
                        LocalDateTime.now()
                )
        );

        // Record stock movement.

        movements.add(
                new StockMovement(
                        productId,
                        "STOCK IN",
                        quantity,
                        "Supplier: " + supplier.getName()
                )
        );

        // BATCH-WISE EXPIRY TRACKING

        if (batchCode != null && !batchCode.isBlank()
                && expiryDate != null) {

            batches.add(
                    new ProductBatch(
                            batchCode,
                            productId,
                            quantity,
                            expiryDate
                    )
            );
        }
    }

    // ==================================
    // SALES MANAGEMENT
    // ==================================

    public Sale sellProduct(int productId, int quantity) {

        Product product = getProduct(productId);

        // Reduce stock after sale.

        product.removeStock(quantity);

        BigDecimal revenue = product.getSellingPrice()
                .multiply(BigDecimal.valueOf(quantity));

        BigDecimal cost = product.getPurchasePrice()
                .multiply(BigDecimal.valueOf(quantity));

        BigDecimal profit = revenue.subtract(cost);

        // Create sale record.

        Sale sale = new Sale(
                nextSaleId++,
                productId,
                quantity,
                revenue,
                profit,
                LocalDateTime.now()
        );

        sales.add(sale);

        // Record stock movement.

        movements.add(
                new StockMovement(
                        productId,
                        "SALE",
                        quantity,
                        "Customer sale"
                )
        );

        return sale;
    }

    // ==================================
    // LOW STOCK ALERT
    // ==================================

    public List<Product> getLowStockProducts() {

        return products.findAll()
                .stream()
                .filter(Product::isLowStock)
                .toList();
    }

    // ==================================
    // EXPIRY MANAGEMENT
    // ==================================

    public List<ProductBatch> getExpiredBatches() {

        return batches.stream()
                .filter(ProductBatch::isExpired)
                .toList();
    }

    public List<ProductBatch> getNearExpiryBatches(int days) {

        return batches.stream()
                .filter(b -> b.isNearExpiry(days))
                .toList();
    }

    // ==================================
    // HISTORY
    // ==================================

    public List<Purchase> getPurchases() {
        return List.copyOf(purchases);
    }

    public List<Sale> getSales() {
        return List.copyOf(sales);
    }

    public List<StockMovement> getMovements() {
        return List.copyOf(movements);
    }

    // ==================================
    // SALES REPORT
    // ==================================

    public BigDecimal totalRevenue() {

        return sales.stream()
                .map(Sale::getRevenue)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    // PROFIT REPORT

    public BigDecimal totalEstimatedProfit() {

        return sales.stream()
                .map(Sale::getEstimatedProfit)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    // ==================================
    // BEST SELLING PRODUCTS
    // ==================================

    public List<Product> bestSellingProducts() {

        Map<Integer, Integer> quantityByProduct =
                sales.stream().collect(
                        Collectors.groupingBy(
                                Sale::getProductId,
                                Collectors.summingInt(
                                        Sale::getQuantity
                                )
                        )
                );

        return products.findAll()
                .stream()
                .sorted(
                        Comparator.comparingInt(
                                (Product p) ->
                                        quantityByProduct.getOrDefault(
                                                p.getId(), 0
                                        )
                        ).reversed()
                )
                .toList();
    }

    // ==================================
    // SMART REORDER ENGINE
    // ==================================

    public List<String> reorderSuggestions(
            int leadTimeDays,
            int safetyStock) {

        if (leadTimeDays < 0 || safetyStock < 0) {
            throw new IllegalArgumentException(
                    "Invalid reorder settings."
            );
        }

        Map<Integer, Integer> soldByProduct =
                sales.stream().collect(
                        Collectors.groupingBy(
                                Sale::getProductId,
                                Collectors.summingInt(
                                        Sale::getQuantity
                                )
                        )
                );

        return products.findAll()
                .stream()
                .map(product -> {

                    int sold = soldByProduct.getOrDefault(
                            product.getId(), 0
                    );

                    // DEMO LOGIC:
                    // Total recorded sales are used as a simple demand proxy.
                    // A real average daily sales calculation needs a date range.

                    int averageDailySales = sold;

                    int reorderPoint =
                            averageDailySales * leadTimeDays
                                    + safetyStock;

                    int suggestedQuantity = Math.max(
                            0,
                            reorderPoint - product.getQuantity()
                    );

                    return "Product: " + product.getName()
                            + " | Current Stock: " + product.getQuantity()
                            + " | Reorder Point: " + reorderPoint
                            + " | Suggested Order: " + suggestedQuantity;

                })
                .filter(line ->
                        !line.endsWith("Suggested Order: 0")
                )
                .toList();
    }
}
