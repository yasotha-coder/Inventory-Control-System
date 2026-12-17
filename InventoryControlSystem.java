import java.io.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

/**
 * Inventory Control System
 * Intermediate-to-advanced Core Java console project.
 *
 * Concepts demonstrated:
 * - Object-oriented programming (encapsulation and classes)
 * - ArrayList and searching/sorting
 * - File handling and persistent storage
 * - Exception handling and input validation
 * - Business logic for purchasing and selling stock
 * - Inventory valuation and reporting
 *
 * Compile: javac InventoryControlSystem.java
 * Run:     java InventoryControlSystem
 */
public class InventoryControlSystem {
    private static final String PRODUCT_FILE = "inventory_products.txt";
    private static final String TRANSACTION_FILE = "inventory_transactions.txt";
    private static final Scanner SC = new Scanner(System.in);

    private final List<Product> products = new ArrayList<Product>();
    private final List<Transaction> transactions = new ArrayList<Transaction>();

    private static class Product {
        private final String id;
        private String name;
        private String category;
        private double price;
        private int quantity;
        private int reorderLevel;

        Product(String id, String name, String category, double price,
                int quantity, int reorderLevel) {
            this.id = id;
            this.name = name;
            this.category = category;
            this.price = price;
            this.quantity = quantity;
            this.reorderLevel = reorderLevel;
        }

        String getId() { return id; }
        String getName() { return name; }
        String getCategory() { return category; }
        double getPrice() { return price; }
        int getQuantity() { return quantity; }
        int getReorderLevel() { return reorderLevel; }

        void updateDetails(String name, String category, double price, int reorderLevel) {
            this.name = name;
            this.category = category;
            this.price = price;
            this.reorderLevel = reorderLevel;
        }

        void addStock(int amount) { quantity += amount; }
        void reduceStock(int amount) { quantity -= amount; }
        double getStockValue() { return price * quantity; }

        String toFileLine() {
            return encode(id) + "|" + encode(name) + "|" + encode(category) + "|"
                    + price + "|" + quantity + "|" + reorderLevel;
        }
    }


    public static void main(String[] args) {
        InventoryControlSystem app = new InventoryControlSystem();
        app.loadData();
        app.run();
    }

    private void run() {
        System.out.println("\n==============================================");
        System.out.println("           INVENTORY CONTROL SYSTEM");
        System.out.println("==============================================");

        boolean running = true;
        while (running) {
            printMenu();
            int choice = readInt("Enter your choice: ", 0, 11);

            switch (choice) {
                case 1: addProduct(); break;
                case 2: viewAllProducts(); break;
                case 3: searchProduct(); break;
                case 4: updateProduct(); break;
                case 5: deleteProduct(); break;
                case 6: purchaseStock(); break;
                case 7: sellProduct(); break;
                case 8: showLowStock(); break;
                case 9: showInventoryReport(); break;
                case 10: showTransactionHistory(); break;
                case 11: saveData(); System.out.println("Data saved."); break;
                case 0:
                    saveData();
                    System.out.println("Inventory saved. Thank you!");
                    running = false;
                    break;
                default: System.out.println("Invalid choice.");
            }
        }
    }

    private void printMenu() {
        System.out.println("\n--------------- MAIN MENU ----------------");
        System.out.println("1.  Add new product");
        System.out.println("2.  View all products");
        System.out.println("3.  Search product");
        System.out.println("4.  Update product details");
        System.out.println("5.  Delete product");
        System.out.println("6.  Purchase / add stock");
        System.out.println("7.  Sell product");
        System.out.println("8.  Low-stock alerts");
        System.out.println("9.  Inventory report");
        System.out.println("10. Transaction history");
        System.out.println("11. Save data");
        System.out.println("0.  Save and exit");
        System.out.println("------------------------------------------");
    }

    private void addProduct() {
        System.out.println("\n--- ADD PRODUCT ---");
        String id = readNonEmpty("Product ID: ");
        if (findProduct(id) != null) {
            System.out.println("A product with this ID already exists.");
            return;
        }
        String name = readNonEmpty("Product name: ");
        String category = readNonEmpty("Category: ");
        double price = readDouble("Unit price: ", 0.01, 100000000);
        int quantity = readInt("Opening quantity: ", 0, 100000000);
        int reorder = readInt("Low-stock threshold: ", 0, 100000000);

        products.add(new Product(id, name, category, price, quantity, reorder));
        saveData();
        System.out.println("Product added successfully.");
    }

    private void viewAllProducts() {
        System.out.println("\n--- PRODUCT INVENTORY ---");
        if (products.isEmpty()) {
            System.out.println("No products available.");
            return;
        }
        List<Product> sorted = new ArrayList<Product>(products);
        Collections.sort(sorted, new Comparator<Product>() {
            public int compare(Product a, Product b) {
                return a.getName().compareToIgnoreCase(b.getName());
            }
        });
        printProductTable(sorted);
    }

    private void searchProduct() {
        System.out.println("\n--- SEARCH PRODUCT ---");
        String key = readNonEmpty("Enter product ID or name: ").toLowerCase();
        List<Product> matches = new ArrayList<Product>();
        for (Product p : products) {
            if (p.getId().toLowerCase().contains(key)
                    || p.getName().toLowerCase().contains(key)) {
                matches.add(p);
            }
        }
        if (matches.isEmpty()) System.out.println("No matching product found.");
        else printProductTable(matches);
    }

    private void updateProduct() {
        System.out.println("\n--- UPDATE PRODUCT ---");
        Product p = findProduct(readNonEmpty("Enter product ID: "));
        if (p == null) {
            System.out.println("Product not found.");
            return;
        }
        System.out.println("Current: " + p.getName() + " | " + p.getCategory()
                + " | Price: " + money(p.getPrice()) + " | Reorder level: " + p.getReorderLevel());
        String name = readOptional("New name (press Enter to keep current): ", p.getName());
        String category = readOptional("New category (press Enter to keep current): ", p.getCategory());
        double price = readOptionalDouble("New unit price (0 to keep current): ", p.getPrice());
        int reorder = readOptionalInt("New low-stock threshold (-1 to keep current): ", p.getReorderLevel());
        p.updateDetails(name, category, price, reorder);
        saveData();
        System.out.println("Product details updated.");
    }

    private void deleteProduct() {
        System.out.println("\n--- DELETE PRODUCT ---");
        Product p = findProduct(readNonEmpty("Enter product ID: "));
        if (p == null) {
            System.out.println("Product not found.");
            return;
        }
        String confirm = readNonEmpty("Delete " + p.getName() + "? (yes/no): ");
        if (confirm.equalsIgnoreCase("yes")) {
            products.remove(p);
            saveData();
            System.out.println("Product deleted.");
        } else {
            System.out.println("Delete cancelled.");
        }
    }

    private void purchaseStock() {
        System.out.println("\n--- PURCHASE / ADD STOCK ---");
        Product p = findProduct(readNonEmpty("Enter product ID: "));
        if (p == null) {
            System.out.println("Product not found.");
            return;
        }
        int amount = readInt("Quantity received: ", 1, 100000000);
        p.addStock(amount);
        transactions.add(new Transaction("PURCHASE", p, amount));
        saveData();
        System.out.println("Stock updated. Available quantity: " + p.getQuantity());
    }

    private void sellProduct() {
        System.out.println("\n--- SELL PRODUCT ---");
        Product p = findProduct(readNonEmpty("Enter product ID: "));
        if (p == null) {
            System.out.println("Product not found.");
            return;
        }
        System.out.println("Available stock: " + p.getQuantity());
        int amount = readInt("Quantity to sell: ", 1, 100000000);
        if (amount > p.getQuantity()) {
            System.out.println("Insufficient stock. Sale was not processed.");
            return;
        }
        p.reduceStock(amount);
        transactions.add(new Transaction("SALE", p, amount));
        saveData();
        System.out.println("\n----------- SALES RECEIPT -----------");
        System.out.println("Product : " + p.getName());
        System.out.println("Quantity: " + amount);
        System.out.println("Price   : " + money(p.getPrice()));
        System.out.println("Total   : " + money(p.getPrice() * amount));
        System.out.println("Remaining stock: " + p.getQuantity());
        System.out.println("-------------------------------------");
    }

    private void showLowStock() {
        System.out.println("\n--- LOW-STOCK ALERTS ---");
        List<Product> low = new ArrayList<Product>();
        for (Product p : products) {
            if (p.getQuantity() <= p.getReorderLevel()) low.add(p);
        }
        if (low.isEmpty()) {
            System.out.println("No low-stock products. Inventory levels are healthy.");
        } else {
            System.out.println("The following products need restocking:");
            printProductTable(low);
        }
    }

    private void showInventoryReport() {
        System.out.println("\n--- INVENTORY REPORT ---");
        int totalUnits = 0;
        double totalValue = 0;
        int lowCount = 0;
        for (Product p : products) {
            totalUnits += p.getQuantity();
            totalValue += p.getStockValue();
            if (p.getQuantity() <= p.getReorderLevel()) lowCount++;
        }
        System.out.println("Number of product types : " + products.size());
        System.out.println("Total units in stock    : " + totalUnits);
        System.out.println("Total inventory value   : " + money(totalValue));
        System.out.println("Products below threshold: " + lowCount);

        List<Product> highestValue = new ArrayList<Product>(products);
        Collections.sort(highestValue, new Comparator<Product>() {
            public int compare(Product a, Product b) {
                return Double.compare(b.getStockValue(), a.getStockValue());
            }
        });
        System.out.println("\nTop products by stock value:");
        int limit = Math.min(5, highestValue.size());
        for (int i = 0; i < limit; i++) {
            Product p = highestValue.get(i);
            System.out.println((i + 1) + ". " + p.getName() + " - " + money(p.getStockValue()));
        }
    }

    private void showTransactionHistory() {
        System.out.println("\n--- TRANSACTION HISTORY ---");
        if (transactions.isEmpty()) {
            System.out.println("No transactions recorded.");
            return;
        }
        System.out.printf("%-10s %-12s %-20s %-8s %-12s %-12s %s%n",
                "TYPE", "PRODUCT ID", "PRODUCT", "QTY", "UNIT PRICE", "TOTAL", "DATE");
        for (Transaction t : transactions) {
            System.out.printf("%-10s %-12s %-20s %-8d %-12s %-12s %s%n",
                    t.type, t.productId, shorten(t.productName, 20), t.quantity,
                    money(t.unitPrice), money(t.total), t.dateTime);
        }
    }

    private void printProductTable(List<Product> list) {
        System.out.printf("%-12s %-20s %-16s %-12s %-10s %-10s %-12s%n",
                "ID", "NAME", "CATEGORY", "PRICE", "QUANTITY", "REORDER", "STOCK VALUE");
        System.out.println("--------------------------------------------------------------------------------------");
        for (Product p : list) {
            System.out.printf("%-12s %-20s %-16s %-12s %-10d %-10d %-12s%n",
                    shorten(p.getId(), 12), shorten(p.getName(), 20),
                    shorten(p.getCategory(), 16), money(p.getPrice()),
                    p.getQuantity(), p.getReorderLevel(), money(p.getStockValue()));
        }
    }

    private Product findProduct(String id) {
        for (Product p : products) {
            if (p.getId().equalsIgnoreCase(id.trim())) return p;
        }
        return null;
    }

    private void loadData() {
        File productFile = new File(PRODUCT_FILE);
        if (productFile.exists()) {
            try (BufferedReader br = new BufferedReader(new FileReader(productFile))) {
                String line;
                while ((line = br.readLine()) != null) {
                    try {
                        String[] x = line.split("\\|", -1);
                        if (x.length != 6) continue;
                        products.add(new Product(decode(x[0]), decode(x[1]), decode(x[2]),
                                Double.parseDouble(x[3]), Integer.parseInt(x[4]),
                                Integer.parseInt(x[5])));
                    } catch (RuntimeException badLine) {
                        System.out.println("Skipped an invalid product record.");
                    }
                }
            } catch (IOException e) {
                System.out.println("Could not load products: " + e.getMessage());
            }
        }

        File transactionFile = new File(TRANSACTION_FILE);
        if (transactionFile.exists()) {
            try (BufferedReader br = new BufferedReader(new FileReader(transactionFile))) {
                String line;
                while ((line = br.readLine()) != null) {
                    try {
                        String[] x = line.split("\\|", -1);
                        if (x.length != 7) continue;
                        transactions.add(new TransactionRecord(decode(x[0]), decode(x[1]),
                                decode(x[2]), Integer.parseInt(x[3]), Double.parseDouble(x[4]),
                                Double.parseDouble(x[5]), decode(x[6])).toTransaction());
                    } catch (RuntimeException badLine) {
                        System.out.println("Skipped an invalid transaction record.");
                    }
                }
            } catch (IOException e) {
                System.out.println("Could not load transactions: " + e.getMessage());
            }
        }
    }

    // Helper record keeps the file format simple while restoring transaction history.
    private static class TransactionRecord {
        String type, id, name, date;
        int quantity;
        double price, total;
        TransactionRecord(String type, String id, String name, int quantity,
                          double price, double total, String date) {
            this.type = type; this.id = id; this.name = name; this.quantity = quantity;
            this.price = price; this.total = total; this.date = date;
        }
        Transaction toTransaction() {
            return new Transaction(type, id, name, quantity, price, total, date);
        }
    }

    private void saveData() {
        try (PrintWriter out = new PrintWriter(new FileWriter(PRODUCT_FILE))) {
            for (Product p : products) out.println(p.toFileLine());
        } catch (IOException e) {
            System.out.println("Error saving products: " + e.getMessage());
        }

        try (PrintWriter out = new PrintWriter(new FileWriter(TRANSACTION_FILE))) {
            for (Transaction t : transactions) out.println(t.toFileLine());
        } catch (IOException e) {
            System.out.println("Error saving transactions: " + e.getMessage());
        }
    }

    private static class Transaction {
        private final String type, productId, productName, dateTime;
        private final int quantity;
        private final double unitPrice, total;

        Transaction(String type, Product product, int quantity) {
            this(type, product.getId(), product.getName(), quantity, product.getPrice(),
                    product.getPrice() * quantity,
                    LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
        }

        Transaction(String type, String id, String name, int quantity,
                    double price, double total, String dateTime) {
            this.type = type; this.productId = id; this.productName = name;
            this.quantity = quantity; this.unitPrice = price; this.total = total;
            this.dateTime = dateTime;
        }

        String toFileLine() {
            return encode(type) + "|" + encode(productId) + "|" + encode(productName)
                    + "|" + quantity + "|" + unitPrice + "|" + total + "|" + encode(dateTime);
        }
    }

    private String readNonEmpty(String prompt) {
        while (true) {
            System.out.print(prompt);
            String value = SC.nextLine().trim();
            if (!value.isEmpty() && value.indexOf('|') < 0) return value;
            System.out.println("Please enter a value. The | character is not allowed.");
        }
    }

    private String readOptional(String prompt, String current) {
        System.out.print(prompt);
        String value = SC.nextLine().trim();
        return value.isEmpty() ? current : value;
    }

    private int readInt(String prompt, int min, int max) {
        while (true) {
            System.out.print(prompt);
            try {
                int value = Integer.parseInt(SC.nextLine().trim());
                if (value >= min && value <= max) return value;
            } catch (NumberFormatException ignored) { }
            System.out.println("Enter a whole number between " + min + " and " + max + ".");
        }
    }

    private int readOptionalInt(String prompt, int current) {
        while (true) {
            System.out.print(prompt);
            String s = SC.nextLine().trim();
            if (s.isEmpty() || s.equals("-1")) return current;
            try {
                int value = Integer.parseInt(s);
                if (value >= 0) return value;
            } catch (NumberFormatException ignored) { }
            System.out.println("Enter a non-negative whole number, -1, or press Enter.");
        }
    }

    private double readDouble(String prompt, double min, double max) {
        while (true) {
            System.out.print(prompt);
            try {
                double value = Double.parseDouble(SC.nextLine().trim());
                if (Double.isFinite(value) && value >= min && value <= max) return value;
            } catch (NumberFormatException ignored) { }
            System.out.println("Enter a valid amount between " + min + " and " + max + ".");
        }
    }

    private double readOptionalDouble(String prompt, double current) {
        while (true) {
            System.out.print(prompt);
            String s = SC.nextLine().trim();
            if (s.isEmpty() || s.equals("0")) return current;
            try {
                double value = Double.parseDouble(s);
                if (Double.isFinite(value) && value > 0) return value;
            } catch (NumberFormatException ignored) { }
            System.out.println("Enter a positive amount, 0, or press Enter.");
        }
    }

    private static String money(double amount) {
        return String.format(Locale.US, "Rs.%.2f", amount);
    }

    private static String shorten(String value, int max) {
        if (value.length() <= max) return value;
        return value.substring(0, max - 3) + "...";
    }

    private static String encode(String value) {
        return Base64.getEncoder().encodeToString(value.getBytes(java.nio.charset.StandardCharsets.UTF_8));
    }

    private static String decode(String value) {
        return new String(Base64.getDecoder().decode(value), java.nio.charset.StandardCharsets.UTF_8);
    }
}
