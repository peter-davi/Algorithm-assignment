package com.csc483.sorting;

/**
 * Collection of sorting algorithm implementations for CSC 483 Assignment.
 *
 * <p>Algorithms implemented (all in-place unless noted):
 * <ol>
 *   <li>Insertion Sort – O(n²) average, O(n) best (nearly-sorted)</li>
 *   <li>Merge Sort     – O(n log n) guaranteed; NOT in-place (O(n) space)</li>
 *   <li>Quick Sort     – O(n log n) average, O(n²) worst; median-of-3 pivot</li>
 *   <li>Heap Sort      – O(n log n) guaranteed; in-place, not stable</li>
 * </ol>
 *
 * <p>Each method also tracks comparisons and swaps/assignments via the
 * {@link SortStats} object passed in.
 *
 * @author Student
 * @version 1.0
 */
public class SortingAlgorithms {

    // ══════════════════════════════════════════════════════════════════════════
    //  1. INSERTION SORT
    // ══════════════════════════════════════════════════════════════════════════

    /**
     * Sorts the array using Insertion Sort.
     *
     * <p>Strategy: Builds sorted sub-array one element at a time by
     * taking each element and inserting it into its correct position
     * in the already-sorted left portion.
     *
     * <p>Time Complexity:
     * <ul>
     *   <li>Best Case:    O(n)   – already sorted; 0 swaps, n-1 comparisons</li>
     *   <li>Average Case: O(n²)  – random order</li>
     *   <li>Worst Case:   O(n²)  – reverse sorted</li>
     * </ul>
     * Space Complexity: O(1) – in-place.
     * Stable: YES.
     *
     * @param arr   integer array to sort (modified in place)
     * @param stats tracking object for comparisons and assignments
     */
    public static void insertionSort(int[] arr, SortStats stats) {
        int n = arr.length;
        for (int i = 1; i < n; i++) {
            int key = arr[i];           // element to insert
            int j   = i - 1;
            // Shift elements that are > key one position to the right
            while (j >= 0) {
                stats.incrementComparisons();
                if (arr[j] > key) {
                    arr[j + 1] = arr[j];
                    stats.incrementSwaps();   // each shift counted as assignment
                    j--;
                } else {
                    break;
                }
            }
            arr[j + 1] = key;
            if (j + 1 != i) stats.incrementSwaps(); // final placement
        }
    }

    // ══════════════════════════════════════════════════════════════════════════
    //  2. MERGE SORT
    // ══════════════════════════════════════════════════════════════════════════

    /**
     * Sorts the array using Merge Sort (top-down recursive).
     *
     * <p>Strategy: Divide the array into halves, sort each half recursively,
     * then merge the two sorted halves.
     *
     * <p>Time Complexity: O(n log n) – ALL cases (best, average, worst).
     * Space Complexity: O(n) – requires auxiliary array; NOT in-place.
     * Stable: YES.
     *
     * @param arr   integer array to sort (modified in place)
     * @param stats tracking object for comparisons and assignments
     */
    public static void mergeSort(int[] arr, SortStats stats) {
        if (arr == null || arr.length <= 1) return;
        int[] aux = new int[arr.length];
        mergeSortHelper(arr, aux, 0, arr.length - 1, stats);
    }

    private static void mergeSortHelper(int[] arr, int[] aux, int lo, int hi, SortStats stats) {
        if (lo >= hi) return;
        int mid = lo + (hi - lo) / 2;
        mergeSortHelper(arr, aux, lo,      mid, stats);
        mergeSortHelper(arr, aux, mid + 1, hi,  stats);
        merge(arr, aux, lo, mid, hi, stats);
    }

    /**
     * Merges two sorted sub-arrays arr[lo..mid] and arr[mid+1..hi].
     */
    private static void merge(int[] arr, int[] aux, int lo, int mid, int hi, SortStats stats) {
        // Copy to auxiliary array
        for (int k = lo; k <= hi; k++) aux[k] = arr[k];

        int i = lo;
        int j = mid + 1;
        for (int k = lo; k <= hi; k++) {
            stats.incrementComparisons();
            if      (i > mid)          { arr[k] = aux[j++]; stats.incrementSwaps(); }
            else if (j > hi)           { arr[k] = aux[i++]; stats.incrementSwaps(); }
            else if (aux[j] < aux[i])  { arr[k] = aux[j++]; stats.incrementSwaps(); }
            else                       { arr[k] = aux[i++]; stats.incrementSwaps(); }
        }
    }

    // ══════════════════════════════════════════════════════════════════════════
    //  3. QUICK SORT  (Median-of-Three Pivot)
    // ══════════════════════════════════════════════════════════════════════════

    /**
     * Sorts the array using Quick Sort with median-of-three pivot selection.
     *
     * <p>Strategy: Pick a pivot using median-of-three (first, middle, last),
     * partition the array around the pivot, then recursively sort sub-arrays.
     * Median-of-three reduces the chance of O(n²) worst-case on sorted input.
     *
     * <p>Time Complexity:
     * <ul>
     *   <li>Best/Average Case: O(n log n)</li>
     *   <li>Worst Case:        O(n²) – all equal or already sorted (mitigated by M3)</li>
     * </ul>
     * Space Complexity: O(log n) – recursion stack.
     * Stable: NO.
     *
     * @param arr   integer array to sort (modified in place)
     * @param stats tracking object
     */
    public static void quickSort(int[] arr, SortStats stats) {
        if (arr == null || arr.length <= 1) return;
        quickSortHelper(arr, 0, arr.length - 1, stats);
    }

    private static void quickSortHelper(int[] arr, int lo, int hi, SortStats stats) {
        if (lo >= hi) return;
        // Use insertion sort for small sub-arrays (optimisation)
        if (hi - lo < 10) {
            for (int i = lo + 1; i <= hi; i++) {
                int key = arr[i];
                int j   = i - 1;
                while (j >= lo) {
                    stats.incrementComparisons();
                    if (arr[j] > key) { arr[j + 1] = arr[j]; stats.incrementSwaps(); j--; }
                    else break;
                }
                arr[j + 1] = key;
            }
            return;
        }
        int pivotIndex = partition(arr, lo, hi, stats);
        quickSortHelper(arr, lo,           pivotIndex - 1, stats);
        quickSortHelper(arr, pivotIndex + 1, hi,           stats);
    }

    /**
     * Lomuto partition scheme with median-of-three pivot.
     *
     * @return final pivot index
     */
    private static int partition(int[] arr, int lo, int hi, SortStats stats) {
        // Median-of-three pivot selection
        int mid = lo + (hi - lo) / 2;
        stats.incrementComparisons();
        if (arr[lo] > arr[mid])  swap(arr, lo,  mid,  stats);
        stats.incrementComparisons();
        if (arr[lo] > arr[hi])   swap(arr, lo,  hi,   stats);
        stats.incrementComparisons();
        if (arr[mid] > arr[hi])  swap(arr, mid, hi,   stats);
        // arr[mid] is now the median; move pivot to hi-1
        swap(arr, mid, hi - 1, stats);
        int pivot = arr[hi - 1];

        int i = lo;
        for (int j = lo; j < hi - 1; j++) {
            stats.incrementComparisons();
            if (arr[j] <= pivot) {
                swap(arr, i, j, stats);
                i++;
            }
        }
        swap(arr, i, hi - 1, stats);
        return i;
    }

    // ══════════════════════════════════════════════════════════════════════════
    //  4. HEAP SORT
    // ══════════════════════════════════════════════════════════════════════════

    /**
     * Sorts the array using Heap Sort.
     *
     * <p>Strategy:
     * <ol>
     *   <li>Build a max-heap from the array (heapify).</li>
     *   <li>Repeatedly extract the maximum element (root) and place it at the end.</li>
     * </ol>
     *
     * <p>Time Complexity: O(n log n) – ALL cases.
     * Space Complexity: O(1) – in-place (heap built within the array).
     * Stable: NO.
     *
     * @param arr   integer array to sort (modified in place)
     * @param stats tracking object
     */
    public static void heapSort(int[] arr, SortStats stats) {
        if (arr == null || arr.length <= 1) return;
        int n = arr.length;

        // Phase 1: Build max-heap (heapify from last non-leaf)
        for (int i = n / 2 - 1; i >= 0; i--) {
            siftDown(arr, n, i, stats);
        }

        // Phase 2: Extract elements one by one
        for (int i = n - 1; i > 0; i--) {
            swap(arr, 0, i, stats);          // move current max to end
            siftDown(arr, i, 0, stats);      // restore heap property
        }
    }

    /**
     * Sifts down element at position {@code root} in a max-heap of size {@code n}.
     */
    private static void siftDown(int[] arr, int n, int root, SortStats stats) {
        int largest = root;
        int left    = 2 * root + 1;
        int right   = 2 * root + 2;

        stats.incrementComparisons();
        if (left < n && arr[left] > arr[largest]) largest = left;

        stats.incrementComparisons();
        if (right < n && arr[right] > arr[largest]) largest = right;

        if (largest != root) {
            swap(arr, root, largest, stats);
            siftDown(arr, n, largest, stats);
        }
    }

    // ══════════════════════════════════════════════════════════════════════════
    //  Utility
    // ══════════════════════════════════════════════════════════════════════════

    /** Swaps elements at positions i and j, incrementing swap counter. */
    private static void swap(int[] arr, int i, int j, SortStats stats) {
        if (i == j) return;
        int tmp  = arr[i];
        arr[i]   = arr[j];
        arr[j]   = tmp;
        stats.incrementSwaps();
    }

    /**
     * Verifies that an array is sorted in non-decreasing order.
     *
     * @param arr array to verify
     * @return true if sorted, false otherwise
     */
    public static boolean isSorted(int[] arr) {
        for (int i = 1; i < arr.length; i++) {
            if (arr[i] < arr[i - 1]) return false;
        }
        return true;
    }
}
