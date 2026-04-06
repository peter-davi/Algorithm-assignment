package com.csc483.search;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

/**
 * Provides search methods for Product arrays.
 *
 * <p>Includes:
 * <ul>
 *   <li>Sequential search by ID – O(n)</li>
 *   <li>Binary search by ID   – O(log n), requires sorted array</li>
 *   <li>Sequential search by name – O(n)</li>
 *   <li>Hybrid approach: HashMap index for name searches – O(1) average</li>
 * </ul>
 *
 * @author Student
 * @version 1.0
 */
public class ProductSearch {

    // ── Hybrid index: name (lowercase) → Product ───────────────────────────────
    private final Map<String, Product> nameIndex = new HashMap<>();

    // ── Count trackers (for empirical analysis) ────────────────────────────────
    private int lastComparisonCount = 0;

    /** @return comparisons made in the last search call */
    public int getLastComparisonCount() { return lastComparisonCount; }

    // ══════════════════════════════════════════════════════════════════════════
    //  Part B – Search Methods
    // ══════════════════════════════════════════════════════════════════════════

    /**
     * Searches for a product by ID using sequential (linear) search.
     *
     * <p>Time Complexity:
     * <ul>
     *   <li>Best Case:    O(1)   – target is the first element</li>
     *   <li>Average Case: O(n/2) – target is near the middle</li>
     *   <li>Worst Case:   O(n)   – target is last or not found</li>
     * </ul>
     *
     * @param products array of products (any order)
     * @param targetId the product ID to find
     * @return the matching Product, or null if not found
     */
    public Product sequentialSearchById(Product[] products, int targetId) {
        if (products == null) return null;
        lastComparisonCount = 0;

        for (Product product : products) {
            lastComparisonCount++;
            if (product != null && product.getProductId() == targetId) {
                return product;
            }
        }
        return null;
    }

    /**
     * Searches for a product by ID using binary search.
     *
     * <p><b>Precondition:</b> the {@code products} array MUST be sorted in
     * ascending order by {@code productId}; otherwise the result is undefined.
     *
     * <p>Time Complexity:
     * <ul>
     *   <li>Best Case:    O(1)      – target is the middle element</li>
     *   <li>Average Case: O(log n)  – halving search space each step</li>
     *   <li>Worst Case:   O(log n)  – target not found</li>
     * </ul>
     *
     * @param products sorted array of products
     * @param targetId the product ID to find
     * @return the matching Product, or null if not found
     */
    public Product binarySearchById(Product[] products, int targetId) {
        if (products == null) return null;
        lastComparisonCount = 0;

        int low  = 0;
        int high = products.length - 1;

        while (low <= high) {
            int mid = low + (high - low) / 2;   // avoids integer overflow
            lastComparisonCount++;

            if (products[mid] == null) {
                high = mid - 1;
                continue;
            }

            int midId = products[mid].getProductId();

            if (midId == targetId) {
                return products[mid];            // found
            } else if (midId < targetId) {
                low = mid + 1;                   // search right half
            } else {
                high = mid - 1;                  // search left half
            }
        }
        return null;                             // not found
    }

    /**
     * Searches for a product by name using sequential search.
     * Case-insensitive comparison.
     *
     * <p>Time Complexity: O(n) – names are unsorted.
     *
     * @param products  array of products (any order)
     * @param targetName the product name to find
     * @return the matching Product, or null if not found
     */
    public Product searchByName(Product[] products, String targetName) {
        if (products == null || targetName == null) return null;
        lastComparisonCount = 0;

        String lowerTarget = targetName.toLowerCase();
        for (Product product : products) {
            lastComparisonCount++;
            if (product != null && product.getProductName().toLowerCase().equals(lowerTarget)) {
                return product;
            }
        }
        return null;
    }

    // ══════════════════════════════════════════════════════════════════════════
    //  Part C – Hybrid Search Approach
    // ══════════════════════════════════════════════════════════════════════════

    /**
     * Builds the name-based HashMap index from an existing product array.
     *
     * <p>Time Complexity: O(n)
     *
     * @param products array of products to index
     */
    public void buildNameIndex(Product[] products) {
        nameIndex.clear();
        if (products == null) return;
        for (Product p : products) {
            if (p != null) {
                nameIndex.put(p.getProductName().toLowerCase(), p);
            }
        }
    }

    /**
     * Performs a fast name lookup using the HashMap index.
     *
     * <p>Time Complexity: O(1) average, O(n) worst case (hash collisions)
     *
     * @param targetName product name to search
     * @return the matching Product, or null if not found / index not built
     */
    public Product hybridSearchByName(String targetName) {
        if (targetName == null) return null;
        return nameIndex.get(targetName.toLowerCase());
    }

    /**
     * Adds a new product to the sorted array while maintaining sort order,
     * and simultaneously updates the name index.
     *
     * <p>Strategy: insertion into a sorted array via right-shift.
     *
     * <p>Time Complexity:
     * <ul>
     *   <li>Insert into sorted array: O(n) – worst case shift</li>
     *   <li>Update HashMap index:     O(1) average</li>
     * </ul>
     *
     * @param products   sorted array with at least one null slot at the end
     * @param size       current number of valid products in the array
     * @param newProduct product to insert
     * @return new size after insertion
     * @throws IllegalArgumentException if array is full (no null slot available)
     */
    public int addProduct(Product[] products, int size, Product newProduct) {
        if (products == null || newProduct == null)
            throw new IllegalArgumentException("Array and product must not be null.");
        if (size >= products.length)
            throw new IllegalArgumentException("Array is full; cannot insert.");

        // Find correct insertion position (maintain ascending productId order)
        int insertPos = size;
        for (int i = 0; i < size; i++) {
            if (newProduct.getProductId() < products[i].getProductId()) {
                insertPos = i;
                break;
            }
        }

        // Shift elements right to make room
        for (int i = size; i > insertPos; i--) {
            products[i] = products[i - 1];
        }

        // Place the new product
        products[insertPos] = newProduct;

        // Update the name index
        nameIndex.put(newProduct.getProductName().toLowerCase(), newProduct);

        return size + 1;
    }

    /**
     * Sorts a product array in ascending order by productId using Arrays.sort.
     * Required precondition for binary search.
     *
     * <p>Time Complexity: O(n log n)
     *
     * @param products array to sort
     */
    public void sortById(Product[] products) {
        if (products == null) return;
        Arrays.sort(products, (a, b) -> {
            if (a == null && b == null) return 0;
            if (a == null) return 1;
            if (b == null) return -1;
            return Integer.compare(a.getProductId(), b.getProductId());
        });
    }
}
