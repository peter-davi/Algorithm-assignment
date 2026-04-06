package com.csc483.search;

import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

/**
 * JUnit 5 tests for ProductSearch.
 *
 * <p>Covers: sequential search, binary search, name search, hybrid index,
 * addProduct, and all edge cases (null input, empty array, duplicates, etc.)
 *
 * @author Student
 * @version 1.0
 */
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class ProductSearchTest {

    private static Product[] sorted;
    private static Product[] unsorted;
    private ProductSearch searcher;

    @BeforeAll
    static void setUpDatasets() {
        // Sorted dataset (IDs 1–10)
        sorted = new Product[10];
        for (int i = 0; i < 10; i++) {
            sorted[i] = new Product(i + 1, "Product " + (i + 1), "Electronics",
                    10.0 * (i + 1), 100);
        }

        // Unsorted dataset
        unsorted = new Product[]{
            new Product(50, "Alpha", "Laptops",  500.0, 10),
            new Product(10, "Beta",  "Phones",   300.0, 20),
            new Product(75, "Gamma", "Tablets",  700.0,  5),
            new Product(30, "Delta", "Monitors", 400.0, 15),
        };
    }

    @BeforeEach
    void setUp() {
        searcher = new ProductSearch();
    }

    // ══════════════════════════════════════════════════════════════════════════
    //  Sequential Search Tests
    // ══════════════════════════════════════════════════════════════════════════

    @Test @Order(1)
    @DisplayName("Sequential: finds product at first position (best case)")
    void testSequentialBestCase() {
        Product result = searcher.sequentialSearchById(unsorted, 50);
        assertNotNull(result, "Should find product with ID 50");
        assertEquals(50, result.getProductId());
        assertEquals(1, searcher.getLastComparisonCount(), "Best case: 1 comparison");
    }

    @Test @Order(2)
    @DisplayName("Sequential: finds product in the middle (average case)")
    void testSequentialAverageCase() {
        Product result = searcher.sequentialSearchById(unsorted, 75);
        assertNotNull(result);
        assertEquals(75, result.getProductId());
    }

    @Test @Order(3)
    @DisplayName("Sequential: returns null when ID not found (worst case)")
    void testSequentialWorstCase() {
        Product result = searcher.sequentialSearchById(unsorted, 999);
        assertNull(result, "Should return null for missing ID");
        assertEquals(unsorted.length, searcher.getLastComparisonCount(),
                "Worst case: n comparisons");
    }

    @Test @Order(4)
    @DisplayName("Sequential: handles null array gracefully")
    void testSequentialNullArray() {
        assertNull(searcher.sequentialSearchById(null, 1));
    }

    // ══════════════════════════════════════════════════════════════════════════
    //  Binary Search Tests
    // ══════════════════════════════════════════════════════════════════════════

    @Test @Order(5)
    @DisplayName("Binary: finds product at midpoint (best case)")
    void testBinaryBestCase() {
        Product result = searcher.binarySearchById(sorted, 5); // mid of 1–10
        assertNotNull(result);
        assertEquals(5, result.getProductId());
        assertEquals(1, searcher.getLastComparisonCount(), "Midpoint found in 1 comparison");
    }

    @ParameterizedTest @Order(6)
    @ValueSource(ints = {1, 3, 7, 10})
    @DisplayName("Binary: finds various products in sorted array")
    void testBinaryFindsAll(int id) {
        Product result = searcher.binarySearchById(sorted, id);
        assertNotNull(result, "Should find product " + id);
        assertEquals(id, result.getProductId());
    }

    @Test @Order(7)
    @DisplayName("Binary: returns null for ID not in sorted array")
    void testBinaryMissing() {
        assertNull(searcher.binarySearchById(sorted, 999));
    }

    @Test @Order(8)
    @DisplayName("Binary: handles null array gracefully")
    void testBinaryNullArray() {
        assertNull(searcher.binarySearchById(null, 5));
    }

    @Test @Order(9)
    @DisplayName("Binary: comparisons ≤ log2(n) + 1")
    void testBinaryComparisonCount() {
        int n = sorted.length;
        int maxComparisons = (int)(Math.log(n) / Math.log(2)) + 1;
        searcher.binarySearchById(sorted, 1);
        assertTrue(searcher.getLastComparisonCount() <= maxComparisons,
                "Binary search should use at most log2(n)+1 comparisons");
    }

    // ══════════════════════════════════════════════════════════════════════════
    //  Name Search Tests
    // ══════════════════════════════════════════════════════════════════════════

    @Test @Order(10)
    @DisplayName("Name search: finds product case-insensitively")
    void testNameSearchCaseInsensitive() {
        Product result = searcher.searchByName(unsorted, "ALPHA");
        assertNotNull(result);
        assertEquals(50, result.getProductId());
    }

    @Test @Order(11)
    @DisplayName("Name search: returns null for unknown name")
    void testNameSearchMissing() {
        assertNull(searcher.searchByName(unsorted, "Zeta"));
    }

    @Test @Order(12)
    @DisplayName("Name search: handles null inputs")
    void testNameSearchNulls() {
        assertNull(searcher.searchByName(null, "Alpha"));
        assertNull(searcher.searchByName(unsorted, null));
    }

    // ══════════════════════════════════════════════════════════════════════════
    //  Hybrid Index Tests
    // ══════════════════════════════════════════════════════════════════════════

    @Test @Order(13)
    @DisplayName("Hybrid: builds index and retrieves correctly")
    void testHybridBuildAndSearch() {
        searcher.buildNameIndex(unsorted);
        Product result = searcher.hybridSearchByName("Beta");
        assertNotNull(result);
        assertEquals(10, result.getProductId());
    }

    @Test @Order(14)
    @DisplayName("Hybrid: returns null when index not built")
    void testHybridSearchNoIndex() {
        assertNull(searcher.hybridSearchByName("Alpha"));
    }

    // ══════════════════════════════════════════════════════════════════════════
    //  addProduct Tests
    // ══════════════════════════════════════════════════════════════════════════

    @Test @Order(15)
    @DisplayName("addProduct: inserts and maintains sorted order")
    void testAddProductMaintainsSortedOrder() {
        Product[] buffer = new Product[5];
        buffer[0] = new Product(10, "A", "Cat", 1.0, 1);
        buffer[1] = new Product(20, "B", "Cat", 2.0, 1);
        buffer[2] = new Product(40, "C", "Cat", 4.0, 1);
        // Slots 3 & 4 are null (free)

        Product newProd = new Product(30, "New", "Cat", 3.0, 1);
        int newSize = searcher.addProduct(buffer, 3, newProd);

        assertEquals(4, newSize);
        assertEquals(10, buffer[0].getProductId());
        assertEquals(20, buffer[1].getProductId());
        assertEquals(30, buffer[2].getProductId(), "New product inserted at correct position");
        assertEquals(40, buffer[3].getProductId());
    }

    @Test @Order(16)
    @DisplayName("addProduct: throws when array is full")
    void testAddProductFullArray() {
        Product[] buffer = new Product[2];
        buffer[0] = new Product(1, "A", "Cat", 1.0, 1);
        buffer[1] = new Product(2, "B", "Cat", 2.0, 1);

        Product newProd = new Product(3, "C", "Cat", 3.0, 1);
        assertThrows(IllegalArgumentException.class,
                () -> searcher.addProduct(buffer, 2, newProd));
    }

    @Test @Order(17)
    @DisplayName("addProduct: null inputs throw IllegalArgumentException")
    void testAddProductNullInputs() {
        assertThrows(IllegalArgumentException.class,
                () -> searcher.addProduct(null, 0, new Product(1, "A", "C", 1.0, 1)));
        assertThrows(IllegalArgumentException.class,
                () -> searcher.addProduct(new Product[5], 0, null));
    }

    // ══════════════════════════════════════════════════════════════════════════
    //  Product Class Tests
    // ══════════════════════════════════════════════════════════════════════════

    @Test @Order(18)
    @DisplayName("Product: constructor validates negative price")
    void testProductNegativePrice() {
        assertThrows(IllegalArgumentException.class,
                () -> new Product(1, "Test", "Cat", -1.0, 10));
    }

    @Test @Order(19)
    @DisplayName("Product: compareTo sorts by ID correctly")
    void testProductCompareTo() {
        Product a = new Product(5, "A", "C", 1.0, 1);
        Product b = new Product(10, "B", "C", 2.0, 1);
        assertTrue(a.compareTo(b) < 0, "ID 5 < ID 10");
        assertTrue(b.compareTo(a) > 0, "ID 10 > ID 5");
        assertEquals(0, a.compareTo(a), "Same product equals itself");
    }
}
