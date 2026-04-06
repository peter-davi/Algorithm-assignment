package com.csc483.search;

/**
 * TechMart Search Performance Benchmark.
 *
 * <p>Generates 100,000 random products and measures execution times for:
 * <ul>
 *   <li>Sequential search – best, average, and worst cases</li>
 *   <li>Binary search    – best, average, and worst cases</li>
 *   <li>Hybrid name search</li>
 * </ul>
 *
 * @author Student
 * @version 1.0
 */
public class SearchBenchmark {

    private static final int DATASET_SIZE = 100_000;
    private static final int WARM_UP_RUNS = 3;
    private static final int TIMED_RUNS   = 5;

    public static void main(String[] args) {

        System.out.println("Generating dataset of " + DATASET_SIZE + " products...");
        Product[]     products = DataGenerator.generateProducts(DATASET_SIZE);
        ProductSearch searcher = new ProductSearch();

        // ── Sequential search benchmark (unsorted array) ────────────────────
        double seqBest    = benchmarkSequentialBest(products, searcher);
        double seqAverage = benchmarkSequentialAverage(products, searcher);
        double seqWorst   = benchmarkSequentialWorst(products, searcher);

        // ── Sort for binary search ────────────────────────────────────────────
        searcher.sortById(products);

        // ── Binary search benchmark (sorted array) ────────────────────────────
        double binBest    = benchmarkBinaryBest(products, searcher);
        double binAverage = benchmarkBinaryAverage(products, searcher);
        double binWorst   = benchmarkBinaryWorst(products, searcher);

        // ── Hybrid name search ────────────────────────────────────────────────
        searcher.buildNameIndex(products);
        double hybridSearch = benchmarkHybridSearch(products, searcher);
        double hybridInsert = benchmarkHybridInsert(searcher);

        // ── Performance ratio ─────────────────────────────────────────────────
        double ratio = seqAverage / binAverage;

        // ── Print results ─────────────────────────────────────────────────────
        printResults(seqBest, seqAverage, seqWorst,
                     binBest, binAverage, binWorst,
                     hybridSearch, hybridInsert, ratio);
    }

    // ══════════════════════════════════════════════════════════════════════════
    //  Sequential Benchmarks
    // ══════════════════════════════════════════════════════════════════════════

    /** Best case: search for the ID stored at index 0. */
    private static double benchmarkSequentialBest(Product[] products, ProductSearch s) {
        int firstId = products[0].getProductId();
        warmUp(() -> s.sequentialSearchById(products, firstId));
        long total = 0;
        for (int i = 0; i < TIMED_RUNS; i++) {
            long start = System.nanoTime();
            s.sequentialSearchById(products, firstId);
            total += System.nanoTime() - start;
        }
        return nanoToMs(total / TIMED_RUNS);
    }

    /** Average case: search for a random existing ID. */
    private static double benchmarkSequentialAverage(Product[] products, ProductSearch s) {
        int targetId = DataGenerator.randomExistingId(products);
        warmUp(() -> s.sequentialSearchById(products, targetId));
        long total = 0;
        for (int i = 0; i < TIMED_RUNS; i++) {
            long start = System.nanoTime();
            s.sequentialSearchById(products, targetId);
            total += System.nanoTime() - start;
        }
        return nanoToMs(total / TIMED_RUNS);
    }

    /** Worst case: search for an ID that does not exist. */
    private static double benchmarkSequentialWorst(Product[] products, ProductSearch s) {
        int missingId = DataGenerator.guaranteedMissingId(products);
        warmUp(() -> s.sequentialSearchById(products, missingId));
        long total = 0;
        for (int i = 0; i < TIMED_RUNS; i++) {
            long start = System.nanoTime();
            s.sequentialSearchById(products, missingId);
            total += System.nanoTime() - start;
        }
        return nanoToMs(total / TIMED_RUNS);
    }

    // ══════════════════════════════════════════════════════════════════════════
    //  Binary Benchmarks
    // ══════════════════════════════════════════════════════════════════════════

    /** Best case: ID is at the exact midpoint of the sorted array. */
    private static double benchmarkBinaryBest(Product[] products, ProductSearch s) {
        int midId = products[products.length / 2].getProductId();
        warmUp(() -> s.binarySearchById(products, midId));
        long total = 0;
        for (int i = 0; i < TIMED_RUNS; i++) {
            long start = System.nanoTime();
            s.binarySearchById(products, midId);
            total += System.nanoTime() - start;
        }
        return nanoToMs(total / TIMED_RUNS);
    }

    /** Average case: random existing ID. */
    private static double benchmarkBinaryAverage(Product[] products, ProductSearch s) {
        int targetId = DataGenerator.randomExistingId(products);
        warmUp(() -> s.binarySearchById(products, targetId));
        long total = 0;
        for (int i = 0; i < TIMED_RUNS; i++) {
            long start = System.nanoTime();
            s.binarySearchById(products, targetId);
            total += System.nanoTime() - start;
        }
        return nanoToMs(total / TIMED_RUNS);
    }

    /** Worst case: ID not found (maximum iterations). */
    private static double benchmarkBinaryWorst(Product[] products, ProductSearch s) {
        int missingId = DataGenerator.guaranteedMissingId(products);
        warmUp(() -> s.binarySearchById(products, missingId));
        long total = 0;
        for (int i = 0; i < TIMED_RUNS; i++) {
            long start = System.nanoTime();
            s.binarySearchById(products, missingId);
            total += System.nanoTime() - start;
        }
        return nanoToMs(total / TIMED_RUNS);
    }

    // ══════════════════════════════════════════════════════════════════════════
    //  Hybrid Benchmarks
    // ══════════════════════════════════════════════════════════════════════════

    /** Average hybrid name-search time. */
    private static double benchmarkHybridSearch(Product[] products, ProductSearch s) {
        String targetName = products[50_000].getProductName();
        warmUp(() -> s.hybridSearchByName(targetName));
        long total = 0;
        for (int i = 0; i < TIMED_RUNS; i++) {
            long start = System.nanoTime();
            s.hybridSearchByName(targetName);
            total += System.nanoTime() - start;
        }
        return nanoToMs(total / TIMED_RUNS);
    }

    /** Average insert time via addProduct (uses a small buffer array). */
    private static double benchmarkHybridInsert(ProductSearch s) {
        // Build a small sorted array with one spare slot
        Product[] small = DataGenerator.generateProducts(10);
        java.util.Arrays.sort(small, java.util.Comparator.comparingInt(Product::getProductId));
        Product[] buffer = new Product[11];
        System.arraycopy(small, 0, buffer, 0, 10);

        Product newProd = new Product(999_999, "Test Insert Pro", "Laptops", 999.99, 5);
        warmUp(() -> {});

        long total = 0;
        for (int i = 0; i < TIMED_RUNS; i++) {
            // Reset buffer
            System.arraycopy(small, 0, buffer, 0, 10);
            buffer[10] = null;
            long start = System.nanoTime();
            s.addProduct(buffer, 10, newProd);
            total += System.nanoTime() - start;
        }
        return nanoToMs(total / TIMED_RUNS);
    }

    // ══════════════════════════════════════════════════════════════════════════
    //  Helpers
    // ══════════════════════════════════════════════════════════════════════════

    private static void warmUp(Runnable r) {
        for (int i = 0; i < WARM_UP_RUNS; i++) r.run();
    }

    private static double nanoToMs(long nanos) {
        return nanos / 1_000_000.0;
    }

    private static void printResults(
            double seqBest, double seqAvg, double seqWorst,
            double binBest, double binAvg, double binWorst,
            double hybSearch, double hybInsert, double ratio) {

        String line = "=".repeat(64);
        System.out.println("\n" + line);
        System.out.printf("  TECHMART SEARCH PERFORMANCE ANALYSIS (n = %,d products)%n", DATASET_SIZE);
        System.out.println(line);

        System.out.println("\nSEQUENTIAL SEARCH:");
        System.out.printf("  Best Case  (ID found at position 0): %8.3f ms%n", seqBest);
        System.out.printf("  Average Case (random existing ID)  : %8.3f ms%n", seqAvg);
        System.out.printf("  Worst Case   (ID not found)        : %8.3f ms%n", seqWorst);

        System.out.println("\nBINARY SEARCH:");
        System.out.printf("  Best Case  (ID at midpoint)        : %8.3f ms%n", binBest);
        System.out.printf("  Average Case (random existing ID)  : %8.3f ms%n", binAvg);
        System.out.printf("  Worst Case   (ID not found)        : %8.3f ms%n", binWorst);

        System.out.printf("%nPERFORMANCE IMPROVEMENT: Binary search is ~%.0fx faster on average%n", ratio);

        System.out.println("\nHYBRID NAME SEARCH:");
        System.out.printf("  Average search time : %8.3f ms%n", hybSearch);
        System.out.printf("  Average insert time : %8.3f ms%n", hybInsert);

        System.out.println("\n" + line);

        // ── Theoretical comparison table ─────────────────────────────────────
        System.out.println("\nTHEORETICAL COMPARISON (n = 100,000):");
        System.out.println("-".repeat(60));
        System.out.printf("%-20s %12s %12s %12s%n", "Algorithm", "Best", "Average", "Worst");
        System.out.println("-".repeat(60));
        System.out.printf("%-20s %12s %12s %12s%n",
                "Sequential Search", "1", "50,000", "100,000");
        System.out.printf("%-20s %12s %12s %12s%n",
                "Binary Search", "1", "~17", "17");
        System.out.println("-".repeat(60));
        System.out.printf("Theoretical speedup: 100,000 / 17 ≈ 5,882x%n");
        System.out.println(line);
    }
}
