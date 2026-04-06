package com.csc483.sorting;

import java.util.Random;

/**
 * Generates various dataset types for sorting benchmark experiments.
 *
 * @author Student
 * @version 1.0
 */
public class SortDataGenerator {

    private static final Random RANDOM = new Random(7); // seeded for reproducibility
    private static final int DISTINCT_VALUES = 10;       // for "many duplicates" dataset

    /**
     * Returns an array of random integers in [0, n*10].
     *
     * @param n size of the array
     * @return randomly ordered integer array
     */
    public static int[] randomOrder(int n) {
        int[] arr = new int[n];
        for (int i = 0; i < n; i++) arr[i] = RANDOM.nextInt(n * 10);
        return arr;
    }

    /**
     * Returns an already-sorted (ascending) array of size n.
     *
     * @param n size of the array
     * @return ascending integer array [0, 1, 2, ... n-1]
     */
    public static int[] alreadySorted(int n) {
        int[] arr = new int[n];
        for (int i = 0; i < n; i++) arr[i] = i;
        return arr;
    }

    /**
     * Returns a reverse-sorted (descending) array of size n.
     *
     * @param n size of the array
     * @return descending integer array [n-1, n-2, ... 0]
     */
    public static int[] reverseSorted(int n) {
        int[] arr = new int[n];
        for (int i = 0; i < n; i++) arr[i] = n - 1 - i;
        return arr;
    }

    /**
     * Returns a nearly-sorted array: 90% sorted, 10% randomly swapped.
     *
     * @param n size of the array
     * @return nearly-sorted integer array
     */
    public static int[] nearlySorted(int n) {
        int[] arr = alreadySorted(n);
        int swaps = Math.max(1, n / 10); // 10% disruption
        for (int i = 0; i < swaps; i++) {
            int a = RANDOM.nextInt(n);
            int b = RANDOM.nextInt(n);
            int tmp = arr[a]; arr[a] = arr[b]; arr[b] = tmp;
        }
        return arr;
    }

    /**
     * Returns an array of size n containing only {@value #DISTINCT_VALUES}
     * distinct values, simulating a dataset with many duplicates.
     *
     * @param n size of the array
     * @return integer array with many repeated values
     */
    public static int[] manyDuplicates(int n) {
        int[] arr = new int[n];
        for (int i = 0; i < n; i++) arr[i] = RANDOM.nextInt(DISTINCT_VALUES);
        return arr;
    }

    /**
     * Returns a deep copy of the given array.
     *
     * @param arr source array
     * @return copied array
     */
    public static int[] copy(int[] arr) {
        int[] copy = new int[arr.length];
        System.arraycopy(arr, 0, copy, 0, arr.length);
        return copy;
    }
}
