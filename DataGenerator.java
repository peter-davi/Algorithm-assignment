package com.csc483.search;

import java.util.HashSet;
import java.util.Random;
import java.util.Set;

/**
 * Utility class for generating test datasets for the TechMart system.
 *
 * @author Student
 * @version 1.0
 */
public class DataGenerator {

    private static final Random RANDOM = new Random(42); // seeded for reproducibility

    /**
     * Generates an array of {@code n} products with unique, random product IDs
     * drawn from the range [1, 200_000].
     *
     * @param n number of products to generate
     * @return array of generated Product objects
     * @throws IllegalArgumentException if n > 200,000 (not enough unique IDs)
     */
    public static Product[] generateProducts(int n) {
        if (n > 200_000)
            throw new IllegalArgumentException("Cannot generate more than 200,000 unique products.");

        Product[] products = new Product[n];
        Set<Integer> usedIds = new HashSet<>(n * 2);

        for (int i = 0; i < n; i++) {
            int id;
            do {
                id = 1 + RANDOM.nextInt(200_000);
            } while (!usedIds.add(id));                  // retry until unique

            double price = 10.0 + RANDOM.nextDouble() * 2990.0; // $10 – $3000
            int    stock = RANDOM.nextInt(500);

            products[i] = new Product(
                    id,
                    Product.generateName(id),
                    Product.generateCategory(id),
                    Math.round(price * 100.0) / 100.0,
                    stock
            );
        }
        return products;
    }

    /**
     * Picks a random product ID that EXISTS in the given array (average-case target).
     *
     * @param products source array
     * @return a valid product ID
     */
    public static int randomExistingId(Product[] products) {
        return products[RANDOM.nextInt(products.length)].getProductId();
    }

    /**
     * Returns an ID guaranteed NOT to be in the array (worst-case target).
     * Scans the array to find a safe miss value.
     *
     * @param products source array
     * @return an ID not present in the array
     */
    public static int guaranteedMissingId(Product[] products) {
        Set<Integer> ids = new HashSet<>();
        for (Product p : products) if (p != null) ids.add(p.getProductId());
        for (int candidate = 200_001; candidate < Integer.MAX_VALUE; candidate++) {
            if (!ids.contains(candidate)) return candidate;
        }
        throw new RuntimeException("Could not find a missing ID (should not happen).");
    }
}
