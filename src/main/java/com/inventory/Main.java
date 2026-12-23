
package com.inventory;

import com.inventory.model.Product;
import com.inventory.model.Supplier;
import com.inventory.service.InventoryService;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Collection;
import java.util.Scanner;

// MAIN CLASS:
// This class handles user input and the application menu.

public class Main {

    private static final Scanner SCANNER =
            new Scanner(System.in);

    private static final InventoryService SERVICE =
            new InventoryService();

    public static void main(String[] args) {

        System.out.println(
                "=========================================="
        );

        System.out.println(
                " SMART INVENTORY & RETAIL MANAGEMENT"
        );

        System.out.println(
                "=========================================="
        );

        boolean running = true;

        // LOOP: Menu repeats until user chooses Exit.

        while (running) {

            printMenu();

            int choice = readInt("Choose option: ");

            try {

                // SWITCH: Select operation according to user choice.

                switch (choice) {

                    case 1 -> addProduct();

                    case 2 -> viewProducts();

                    case 3 -> searchProducts();

                    case 4 -> updateProduct();

                    case 5 -> deleteProduct();

                    case 6 -> addSupplier();

                    case 7 -> purchaseStock();

                    case 8 -> sellProduct();

                    case 9 -> showLowStock();

                    case 10 -> showExpiry();

                    case 11 -> showSalesReport();

                    case 12 -> showMovementHistory();

                    case 13 -> showReorderSuggestions();

                    case 0 -> running = false;

                    default ->
                            System.out.println(
                                    "Invalid menu option."
                            );
                }

            } catch (RuntimeException ex) {

                // EXCEPTION HANDLING:
                // Application reports errors instead of crashing.

                System.out.println(
                        "Operation failed: " + ex.getMessage()
                );
            }
        }

        System.out.println(
                "Thank you for using Smart Inventory System."
        );

        SCANNER.close();
    }

    // ==================================
    // DISPLAY MENU
    // ==================================

    private static void printMenu() {

        System.out.println("\n------------- MAIN MENU -------------");

        System.out.println("1. Add Product");
        System.out.println("2. View All Products");
        System.out.println("3. Search Product");
        System.out.println("4. Update Product");
        System.out.println("5. Delete Product");
        System.out.println("6. Add Supplier");
        System.out.println("7. Purchase Stock");
        System.out.println("8. Sell Product");
        System.out.println("9. Low Stock Alerts");
        System.out.println("10. Expiry Alerts");
        System.out.println("11. Sales & Profit Report");
        System.out.println("12. Stock Movement History");
        System.out.println("13. Smart Reorder Suggestions");
        System.out.println("0. Exit");

        System.out.println("-------------------------------------");
    }

    // ==================================
    // ADD PRODUCT
    // ==================================

    private static void addProduct() {

        int id = readInt("Product ID: ");

        String name = readText("Product name: ");

        String category = readText("Category: ");

        BigDecimal cost = readMoney("Purchase price: ");

        BigDecimal price = readMoney("Selling price: ");

        int quantity = readInt("Opening quantity: ");

        int minimumStock = readInt("Minimum stock level: ");

        Product product = new Product(
                id,
                name,
                category,
                cost,
                price,
                quantity,
                minimumStock
        );

        SERVICE.addProduct(product);

        System.out.println("Product added successfully.");
    }

    // ==================================
    // VIEW PRODUCTS
    // ==================================

    private static void viewProducts() {

        Collection<Product> products =
                SERVICE.getAllProducts();

        if (products.isEmpty()) {

            System.out.println("No products found.");

            return;
        }

        products.forEach(System.out::println);
    }

    // ==================================
    // SEARCH PRODUCT
    // ==================================

    private static void searchProducts() {

        String keyword =
                readText("Enter product name/category: ");

        var results =
                SERVICE.searchProducts(keyword);

        if (results.isEmpty()) {

            System.out.println("No matching products.");

        } else {

            results.forEach(System.out::println);
        }
    }

    // ==================================
    // UPDATE PRODUCT
    // ==================================

    private static void updateProduct() {

        int id = readInt("Product ID to update: ");

        String name = readText("New name: ");

        String category = readText("New category: ");

        BigDecimal cost = readMoney("New purchase price: ");

        BigDecimal price = readMoney("New selling price: ");

        int minimumStock = readInt("New minimum stock: ");

        SERVICE.updateProduct(
                id, name, category, cost, price, minimumStock
        );

        System.out.println("Product updated successfully.");
    }

    // ==================================
    // DELETE PRODUCT
    // ==================================

    private static void deleteProduct() {

        int id = readInt("Product ID to delete: ");

        SERVICE.deleteProduct(id);

        System.out.println("Product deleted successfully.");
    }

    // ==================================
    // ADD SUPPLIER
    // ==================================

    private static void addSupplier() {

        int id = readInt("Supplier ID: ");

        String name = readText("Supplier name: ");

        String phone = readText("Phone: ");

        String address = readText("Address: ");

        Supplier supplier = new Supplier(
                id, name, phone, address
        );

        SERVICE.addSupplier(supplier);

        System.out.println("Supplier added successfully.");
    }

    // ==================================
    // PURCHASE STOCK
    // ==================================

    private static void purchaseStock() {

        int productId = readInt("Product ID: ");

        int supplierId = readInt("Supplier ID: ");

        int quantity = readInt("Quantity purchased: ");

        String batch = readText("Batch code (or -): ");

        LocalDate expiry = null;

        if (!batch.equals("-")) {

            expiry = LocalDate.parse(
                    readText("Expiry date (YYYY-MM-DD): ")
            );
        }

        SERVICE.purchaseStock(
                productId,
                supplierId,
                quantity,
                batch.equals("-") ? null : batch,
                expiry
        );

        System.out.println("Purchase recorded successfully.");
    }

    // ==================================
    // SELL PRODUCT
    // ==================================

    private static void sellProduct() {

        int productId = readInt("Product ID: ");

        int quantity = readInt("Quantity to sell: ");

        System.out.println(
                "Sale completed: "
                        + SERVICE.sellProduct(productId, quantity)
        );
    }

    // ==================================
    // LOW STOCK ALERT
    // ==================================

    private static void showLowStock() {

        var lowStock = SERVICE.getLowStockProducts();

        if (lowStock.isEmpty()) {

            System.out.println("No low-stock products.");

        } else {

            lowStock.forEach(
                    p -> System.out.println("LOW STOCK: " + p)
            );
        }
    }

    // ==================================
    // EXPIRY ALERT
    // ==================================

    private static void showExpiry() {

        System.out.println("Expired batches:");

        var expired = SERVICE.getExpiredBatches();

        if (expired.isEmpty()) {

            System.out.println("None.");

        } else {

            expired.forEach(System.out::println);
        }

        System.out.println(
                "Batches expiring within 7 days:"
        );

        var near = SERVICE.getNearExpiryBatches(7);

        if (near.isEmpty()) {

            System.out.println("None.");

        } else {

            near.forEach(System.out::println);
        }
    }

    // ==================================
    // SALES AND PROFIT REPORT
    // ==================================

    private static void showSalesReport() {

        System.out.println(
                "Total Revenue: " + SERVICE.totalRevenue()
        );

        System.out.println(
                "Estimated Gross Profit: "
                        + SERVICE.totalEstimatedProfit()
        );

        System.out.println("Sales Records:");

        SERVICE.getSales().forEach(System.out::println);

        System.out.println("Best Selling Products:");

        SERVICE.bestSellingProducts()
                .forEach(System.out::println);
    }

    // ==================================
    // STOCK MOVEMENT HISTORY
    // ==================================

    private static void showMovementHistory() {

        var history = SERVICE.getMovements();

        if (history.isEmpty()) {

            System.out.println("No stock movements yet.");

        } else {

            history.forEach(System.out::println);
        }
    }

    // ==================================
    // SMART REORDER SUGGESTIONS
    // ==================================

    private static void showReorderSuggestions() {

        System.out.println(
                "Demo reorder settings: Lead time 3 days, Safety stock 5"
        );

        var suggestions =
                SERVICE.reorderSuggestions(3, 5);

        if (suggestions.isEmpty()) {

            System.out.println("No reorder suggestions.");

        } else {

            suggestions.forEach(System.out::println);
        }
    }

    // ==================================
    // INPUT HELPER METHODS
    // ==================================

    private static int readInt(String prompt) {

        System.out.print(prompt);

        return Integer.parseInt(
                SCANNER.nextLine().trim()
        );
    }

    private static String readText(String prompt) {

        System.out.print(prompt);

        return SCANNER.nextLine().trim();
    }

    private static BigDecimal readMoney(String prompt) {

        System.out.print(prompt);

        return new BigDecimal(
                SCANNER.nextLine().trim()
        );
    }
}
