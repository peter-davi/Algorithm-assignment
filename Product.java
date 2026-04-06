package com.csc483.search;

/**
 * Represents a product in the TechMart online electronics store.
 * Implements Comparable to support sorting by productId.
 *
 * @author Student
 * @version 1.0
 */
public class Product implements Comparable<Product> {

    /** Unique identifier for the product */
    private int productId;

    /** Name of the product */
    private String productName;

    /** Category the product belongs to */
    private String category;

    /** Price of the product */
    private double price;

    /** Number of units in stock */
    private int stockQuantity;

    // ── Constants ──────────────────────────────────────────────────────────────

    private static final String[] CATEGORIES = {
        "Laptops", "Smartphones", "Tablets", "Monitors",
        "Keyboards", "Mice", "Headphones", "Cameras",
        "Printers", "Smart Watches"
    };

    private static final String[] BRANDS = {
        "Apple", "Samsung", "Sony", "Dell", "HP",
        "Lenovo", "Asus", "Acer", "LG", "Microsoft"
    };

    // ── Constructors ───────────────────────────────────────────────────────────

    /**
     * Constructs a Product with all fields specified.
     *
     * @param productId     unique identifier
     * @param productName   name of the product
     * @param category      product category
     * @param price         product price
     * @param stockQuantity units in stock
     */
    public Product(int productId, String productName, String category,
                   double price, int stockQuantity) {
        if (productId <= 0) throw new IllegalArgumentException("Product ID must be positive.");
        if (productName == null || productName.isBlank())
            throw new IllegalArgumentException("Product name cannot be null or blank.");
        if (price < 0) throw new IllegalArgumentException("Price cannot be negative.");
        if (stockQuantity < 0) throw new IllegalArgumentException("Stock quantity cannot be negative.");

        this.productId     = productId;
        this.productName   = productName;
        this.category      = category;
        this.price         = price;
        this.stockQuantity = stockQuantity;
    }

    // ── Getters & Setters ──────────────────────────────────────────────────────

    /** @return the product ID */
    public int getProductId()       { return productId; }

    /** @return the product name */
    public String getProductName()  { return productName; }

    /** @return the category */
    public String getCategory()     { return category; }

    /** @return the price */
    public double getPrice()        { return price; }

    /** @return the stock quantity */
    public int getStockQuantity()   { return stockQuantity; }

    /** @param price new price (must be non-negative) */
    public void setPrice(double price) {
        if (price < 0) throw new IllegalArgumentException("Price cannot be negative.");
        this.price = price;
    }

    /** @param stockQuantity new stock quantity (must be non-negative) */
    public void setStockQuantity(int stockQuantity) {
        if (stockQuantity < 0) throw new IllegalArgumentException("Stock cannot be negative.");
        this.stockQuantity = stockQuantity;
    }

    // ── Comparable ─────────────────────────────────────────────────────────────

    /**
     * Compares products by productId (ascending).
     * Required for binary search to work correctly.
     *
     * @param other the other Product to compare with
     * @return negative, zero, or positive
     */
    @Override
    public int compareTo(Product other) {
        return Integer.compare(this.productId, other.productId);
    }

    // ── Utility ────────────────────────────────────────────────────────────────

    /**
     * Generates a random product name using brand + category pattern.
     *
     * @param id product ID used to seed name generation
     * @return a generated product name string
     */
    public static String generateName(int id) {
        String brand    = BRANDS[id % BRANDS.length];
        String category = CATEGORIES[id % CATEGORIES.length];
        return brand + " " + category + " " + (1000 + (id % 9000));
    }

    /**
     * Returns a random category string.
     *
     * @param id product ID used to pick category
     * @return category string
     */
    public static String generateCategory(int id) {
        return CATEGORIES[id % CATEGORIES.length];
    }

    @Override
    public String toString() {
        return String.format("Product{id=%d, name='%s', category='%s', price=%.2f, stock=%d}",
                productId, productName, category, price, stockQuantity);
    }
}
