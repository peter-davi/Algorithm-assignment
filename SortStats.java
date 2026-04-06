package com.csc483.sorting;

/**
 * Tracks statistical metrics for sorting algorithm analysis.
 *
 * <p>Records comparisons and swaps/assignments made during a sort run.
 * Reset between runs with {@link #reset()}.
 *
 * @author Student
 * @version 1.0
 */
public class SortStats {

    private long comparisons = 0;
    private long swaps       = 0;

    /** Increments the comparison counter by one. */
    public void incrementComparisons() { comparisons++; }

    /** Increments the swap/assignment counter by one. */
    public void incrementSwaps()       { swaps++; }

    /** @return total comparisons since last reset */
    public long getComparisons()       { return comparisons; }

    /** @return total swaps/assignments since last reset */
    public long getSwaps()             { return swaps; }

    /** Resets all counters to zero. */
    public void reset() {
        comparisons = 0;
        swaps       = 0;
    }

    @Override
    public String toString() {
        return String.format("SortStats{comparisons=%,d, swaps=%,d}", comparisons, swaps);
    }
}
