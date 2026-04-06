package com.csc483.sorting;

import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

/**
 * JUnit 5 tests for all sorting algorithms in {@link SortingAlgorithms}.
 *
 * <p>Tests cover: correctness on all data types, edge cases (empty,
 * single-element, all-same, negative values), and comparison count bounds.
 *
 * @author Student
 * @version 1.0
 */
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class SortingAlgorithmsTest {

    private SortStats stats;

    @BeforeEach
    void setUp() { stats = new SortStats(); }

    // ══════════════════════════════════════════════════════════════════════════
    //  Helper
    // ══════════════════════════════════════════════════════════════════════════

    private void assertSorted(int[] arr, String algorithm) {
        assertTrue(SortingAlgorithms.isSorted(arr),
                algorithm + " failed to sort the array correctly");
    }

    // ══════════════════════════════════════════════════════════════════════════
    //  Insertion Sort
    // ══════════════════════════════════════════════════════════════════════════

    @Test @Order(1)
    @DisplayName("Insertion Sort: sorts random array")
    void insertionSortRandom() {
        int[] arr = {5, 2, 9, 1, 7, 3};
        SortingAlgorithms.insertionSort(arr, stats);
        assertSorted(arr, "Insertion Sort");
    }

    @Test @Order(2)
    @DisplayName("Insertion Sort: already sorted array (best case – minimal comparisons)")
    void insertionSortAlreadySorted() {
        int[] arr = {1, 2, 3, 4, 5};
        SortingAlgorithms.insertionSort(arr, stats);
        assertSorted(arr, "Insertion Sort");
        // Best case: exactly n-1 comparisons (no swaps)
        assertEquals(arr.length - 1, stats.getComparisons(),
                "Best case comparisons should be n-1");
        assertEquals(0, stats.getSwaps(), "Best case swaps should be 0");
    }

    @Test @Order(3)
    @DisplayName("Insertion Sort: reverse sorted (worst case)")
    void insertionSortReverse() {
        int[] arr = {5, 4, 3, 2, 1};
        SortingAlgorithms.insertionSort(arr, stats);
        assertSorted(arr, "Insertion Sort");
        // Worst case: n*(n-1)/2 comparisons
        int n = arr.length;
        assertTrue(stats.getComparisons() >= n * (n - 1) / 2 - 2);
    }

    @Test @Order(4)
    @DisplayName("Insertion Sort: empty array")
    void insertionSortEmpty() {
        int[] arr = {};
        assertDoesNotThrow(() -> SortingAlgorithms.insertionSort(arr, stats));
    }

    @Test @Order(5)
    @DisplayName("Insertion Sort: single element")
    void insertionSortSingle() {
        int[] arr = {42};
        SortingAlgorithms.insertionSort(arr, stats);
        assertSorted(arr, "Insertion Sort");
    }

    @Test @Order(6)
    @DisplayName("Insertion Sort: all duplicates")
    void insertionSortDuplicates() {
        int[] arr = {3, 3, 3, 3, 3};
        SortingAlgorithms.insertionSort(arr, stats);
        assertSorted(arr, "Insertion Sort");
    }

    @Test @Order(7)
    @DisplayName("Insertion Sort: negative values")
    void insertionSortNegatives() {
        int[] arr = {-3, -1, -7, 0, 5};
        SortingAlgorithms.insertionSort(arr, stats);
        assertArrayEquals(new int[]{-7, -3, -1, 0, 5}, arr);
    }

    // ══════════════════════════════════════════════════════════════════════════
    //  Merge Sort
    // ══════════════════════════════════════════════════════════════════════════

    @Test @Order(8)
    @DisplayName("Merge Sort: sorts random array")
    void mergeSortRandom() {
        int[] arr = {9, 4, 6, 1, 8, 2};
        SortingAlgorithms.mergeSort(arr, stats);
        assertSorted(arr, "Merge Sort");
    }

    @Test @Order(9)
    @DisplayName("Merge Sort: already sorted (consistent O(n log n))")
    void mergeSortAlreadySorted() {
        int[] arr = {1, 2, 3, 4, 5, 6, 7, 8};
        SortingAlgorithms.mergeSort(arr, stats);
        assertSorted(arr, "Merge Sort");
        // Merge sort should still do O(n log n) comparisons even when sorted
        assertTrue(stats.getComparisons() > 0);
    }

    @Test @Order(10)
    @DisplayName("Merge Sort: reverse sorted")
    void mergeSortReverse() {
        int[] arr = {8, 7, 6, 5, 4, 3, 2, 1};
        SortingAlgorithms.mergeSort(arr, stats);
        assertSorted(arr, "Merge Sort");
    }

    @Test @Order(11)
    @DisplayName("Merge Sort: null array handled gracefully")
    void mergeSortNull() {
        assertDoesNotThrow(() -> SortingAlgorithms.mergeSort(null, stats));
    }

    @Test @Order(12)
    @DisplayName("Merge Sort: large array correctness")
    void mergeSortLargeArray() {
        int[] arr = SortDataGenerator.randomOrder(10_000);
        SortingAlgorithms.mergeSort(arr, stats);
        assertSorted(arr, "Merge Sort");
    }

    // ══════════════════════════════════════════════════════════════════════════
    //  Quick Sort
    // ══════════════════════════════════════════════════════════════════════════

    @Test @Order(13)
    @DisplayName("Quick Sort: sorts random array")
    void quickSortRandom() {
        int[] arr = {3, 6, 8, 10, 1, 2, 1};
        SortingAlgorithms.quickSort(arr, stats);
        assertSorted(arr, "Quick Sort");
    }

    @ParameterizedTest @Order(14)
    @ValueSource(ints = {100, 1000, 10000})
    @DisplayName("Quick Sort: various sizes")
    void quickSortVariousSizes(int n) {
        int[] arr = SortDataGenerator.randomOrder(n);
        SortingAlgorithms.quickSort(arr, stats);
        assertSorted(arr, "Quick Sort");
    }

    @Test @Order(15)
    @DisplayName("Quick Sort: all duplicates (tests three-way handling)")
    void quickSortAllDuplicates() {
        int[] arr = {7, 7, 7, 7, 7, 7, 7};
        SortingAlgorithms.quickSort(arr, stats);
        assertSorted(arr, "Quick Sort");
    }

    @Test @Order(16)
    @DisplayName("Quick Sort: already sorted with median-of-three (no degenerate)")
    void quickSortAlreadySorted() {
        int[] arr = SortDataGenerator.alreadySorted(1000);
        assertDoesNotThrow(() -> SortingAlgorithms.quickSort(arr, stats));
        assertSorted(arr, "Quick Sort");
    }

    // ══════════════════════════════════════════════════════════════════════════
    //  Heap Sort
    // ══════════════════════════════════════════════════════════════════════════

    @Test @Order(17)
    @DisplayName("Heap Sort: sorts random array")
    void heapSortRandom() {
        int[] arr = {4, 10, 3, 5, 1};
        SortingAlgorithms.heapSort(arr, stats);
        assertSorted(arr, "Heap Sort");
    }

    @Test @Order(18)
    @DisplayName("Heap Sort: reverse sorted")
    void heapSortReverse() {
        int[] arr = SortDataGenerator.reverseSorted(1000);
        SortingAlgorithms.heapSort(arr, stats);
        assertSorted(arr, "Heap Sort");
    }

    @Test @Order(19)
    @DisplayName("Heap Sort: comparisons within O(n log n) bounds")
    void heapSortComparisonBound() {
        int n = 1024;
        int[] arr = SortDataGenerator.randomOrder(n);
        SortingAlgorithms.heapSort(arr, stats);
        long maxExpected = (long)(3 * n * (Math.log(n) / Math.log(2)));
        assertTrue(stats.getComparisons() <= maxExpected,
                "Heap sort comparisons exceeded 3n log n bound");
    }

    @Test @Order(20)
    @DisplayName("Heap Sort: empty and single element edge cases")
    void heapSortEdgeCases() {
        assertDoesNotThrow(() -> SortingAlgorithms.heapSort(new int[]{}, stats));
        int[] single = {99};
        SortingAlgorithms.heapSort(single, stats);
        assertEquals(99, single[0]);
    }

    // ══════════════════════════════════════════════════════════════════════════
    //  Cross-algorithm correctness check
    // ══════════════════════════════════════════════════════════════════════════

    @Test @Order(21)
    @DisplayName("All algorithms produce identical result on same input")
    void allAlgorithmsAgree() {
        int[] original = SortDataGenerator.randomOrder(500);

        int[] a1 = SortDataGenerator.copy(original);
        int[] a2 = SortDataGenerator.copy(original);
        int[] a3 = SortDataGenerator.copy(original);
        int[] a4 = SortDataGenerator.copy(original);

        SortingAlgorithms.insertionSort(a1, new SortStats());
        SortingAlgorithms.mergeSort(a2, new SortStats());
        SortingAlgorithms.quickSort(a3, new SortStats());
        SortingAlgorithms.heapSort(a4, new SortStats());

        assertArrayEquals(a1, a2, "Insertion vs Merge mismatch");
        assertArrayEquals(a2, a3, "Merge vs Quick mismatch");
        assertArrayEquals(a3, a4, "Quick vs Heap mismatch");
    }
}
