package com.csc483.sorting;

/**
 * Empirical benchmark comparing Insertion Sort, Merge Sort, Quick Sort,
 * and Heap Sort across multiple input sizes and data characteristics.
 *
 * <p>Experiment design:
 * <ul>
 *   <li>Input sizes: 100, 1,000, 10,000, 100,000</li>
 *   <li>Data types: random, sorted, reverse-sorted, nearly-sorted, many duplicates</li>
 *   <li>Each configuration: average of 5 timed runs</li>
 *   <li>Metrics: execution time (ms), comparisons, swaps</li>
 * </ul>
 *
 * @author Student
 * @version 1.0
 */
public class SortBenchmark {

    private static final int[]   SIZES     = {100, 1_000, 10_000, 100_000};
    private static final int     RUNS      = 5;
    private static final int     WARM_UPS  = 2;
    private static final String  SEP       = "=".repeat(100);
    private static final String  SEP2      = "-".repeat(100);

    // Algorithm name constants
    private static final String INSERTION = "Insertion";
    private static final String MERGE     = "Merge";
    private static final String QUICK     = "Quick";
    private static final String HEAP      = "Heap";

    public static void main(String[] args) {

        String[] dataTypes = {"Random", "Sorted", "Reverse", "Nearly Sorted", "Many Duplicates"};

        for (String dataType : dataTypes) {
            System.out.println("\n" + SEP);
            System.out.printf("  SORTING ALGORITHMS COMPARISON — %s DATA%n", dataType.toUpperCase());
            System.out.println(SEP);
            printTableHeader();

            for (int size : SIZES) {
                int[] original = generateData(dataType, size);
                runAndPrint(INSERTION, size, original);
                runAndPrint(MERGE,     size, original);
                runAndPrint(QUICK,     size, original);
                runAndPrint(HEAP,      size, original);
                System.out.println(SEP2);
            }
        }

        System.out.println("\n" + SEP);
        System.out.println("  CONCLUSIONS");
        System.out.println(SEP);
        System.out.println("  • Quick Sort   – fastest on average for random data (cache-friendly)");
        System.out.println("  • Insertion Sort – competitive only for n ≤ 1,000; best on nearly-sorted data");
        System.out.println("  • Merge Sort   – consistent O(n log n) regardless of data order; uses O(n) extra space");
        System.out.println("  • Heap Sort    – guaranteed O(n log n) in-place; slower in practice (poor cache locality)");
        System.out.println(SEP + "\n");
    }

    // ══════════════════════════════════════════════════════════════════════════
    //  Benchmark core
    // ══════════════════════════════════════════════════════════════════════════

    /**
     * Runs a single algorithm/size combination, averaging RUNS timed executions.
     * Tracks comparisons and swaps from the last run for reporting.
     */
    private static void runAndPrint(String algorithm, int size, int[] original) {
        SortStats stats = new SortStats();
        long totalNs    = 0;

        // Warm-up (not timed)
        for (int w = 0; w < WARM_UPS; w++) {
            int[] tmp = SortDataGenerator.copy(original);
            sort(algorithm, tmp, new SortStats());
        }

        // Timed runs
        for (int r = 0; r < RUNS; r++) {
            int[] data = SortDataGenerator.copy(original);
            stats.reset();

            long start = System.nanoTime();
            sort(algorithm, data, stats);
            totalNs += System.nanoTime() - start;

            // Correctness assertion
            if (!SortingAlgorithms.isSorted(data)) {
                System.err.printf("ERROR: %s failed on %s data (size=%d)%n", algorithm, "?", size);
            }
        }

        double avgMs = (totalNs / RUNS) / 1_000_000.0;

        System.out.printf("  %-10s   %,10d   %10.3f   %,20d   %,15d%n",
                algorithm, size, avgMs,
                stats.getComparisons(), stats.getSwaps());
    }

    /** Dispatches to the correct sorting method. */
    private static void sort(String algorithm, int[] data, SortStats stats) {
        switch (algorithm) {
            case INSERTION -> SortingAlgorithms.insertionSort(data, stats);
            case MERGE     -> SortingAlgorithms.mergeSort(data, stats);
            case QUICK     -> SortingAlgorithms.quickSort(data, stats);
            case HEAP      -> SortingAlgorithms.heapSort(data, stats);
            default        -> throw new IllegalArgumentException("Unknown algorithm: " + algorithm);
        }
    }

    /** Generates a dataset of a given type and size. */
    private static int[] generateData(String type, int size) {
        return switch (type) {
            case "Random"         -> SortDataGenerator.randomOrder(size);
            case "Sorted"         -> SortDataGenerator.alreadySorted(size);
            case "Reverse"        -> SortDataGenerator.reverseSorted(size);
            case "Nearly Sorted"  -> SortDataGenerator.nearlySorted(size);
            case "Many Duplicates"-> SortDataGenerator.manyDuplicates(size);
            default               -> throw new IllegalArgumentException("Unknown data type: " + type);
        };
    }

    private static void printTableHeader() {
        System.out.println(SEP2);
        System.out.printf("  %-10s   %10s   %10s   %20s   %15s%n",
                "Algorithm", "Size", "Time (ms)", "Comparisons", "Swaps");
        System.out.println(SEP2);
    }
}
