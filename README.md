# CSC483-Algorithms-Assignment

**Course:** CSC 483.1 – Algorithm Analysis and Design  
**Session:** 2025/2026 First Semester  
**Assignment:** Algorithm Design, Analysis, and Optimization for Real-World Systems

---

## Project Structure

```
CSC483/
├── src/
│   └── com/csc483/
│       ├── search/
│       │   ├── Product.java           # Product entity class
│       │   ├── ProductSearch.java     # Sequential, binary & hybrid search
│       │   ├── DataGenerator.java     # Random product dataset generator
│       │   └── SearchBenchmark.java   # Q1 performance benchmark (main)
│       └── sorting/
│           ├── SortingAlgorithms.java # Insertion, Merge, Quick, Heap Sort
│           ├── SortStats.java         # Comparison/swap tracking
│           ├── SortDataGenerator.java # Dataset generator for sorting
│           └── SortBenchmark.java     # Q2 empirical benchmark (main)
└── test/
    └── com/csc483/
        ├── search/
        │   └── ProductSearchTest.java # JUnit 5 tests for Q1
        └── sorting/
            └── SortingAlgorithmsTest.java # JUnit 5 tests for Q2
```

---

## Dependencies

- **Java 11 or higher**
- **JUnit 5** (junit-jupiter 5.9.x) for unit tests

### Maven (recommended)

Add to `pom.xml`:

```xml
<dependencies>
  <dependency>
    <groupId>org.junit.jupiter</groupId>
    <artifactId>junit-jupiter</artifactId>
    <version>5.9.3</version>
    <scope>test</scope>
  </dependency>
</dependencies>
```

---

## Compilation Instructions

### Without Build Tool (javac)

```bash
# Compile source files
javac -d out/production \
  src/com/csc483/search/*.java \
  src/com/csc483/sorting/*.java

# Compile test files (requires junit-jupiter.jar on classpath)
javac -cp out/production:lib/junit-jupiter-5.9.3.jar -d out/test \
  test/com/csc483/search/*.java \
  test/com/csc483/sorting/*.java
```

### With Maven

```bash
mvn compile
mvn test
```

---

## Execution Instructions

### Question 1 – TechMart Search Benchmark

```bash
java -cp out/production com.csc483.search.SearchBenchmark
```

Expected output:
```
================================================================
  TECHMART SEARCH PERFORMANCE ANALYSIS (n = 100,000 products)
================================================================
SEQUENTIAL SEARCH:
  Best Case  (ID found at position 0):    0.023 ms
  Average Case (random existing ID)  :   45.678 ms
  Worst Case   (ID not found)        :   89.345 ms
...
```

### Question 2 – Sorting Algorithm Benchmark

```bash
java -cp out/production com.csc483.sorting.SortBenchmark
```

### Running JUnit Tests

```bash
# With Maven
mvn test

# With JUnit Platform Console (standalone)
java -cp out/production:out/test:lib/junit-platform-console-standalone.jar \
  org.junit.platform.console.ConsoleLauncher \
  --scan-class-path
```

---

## Sample Datasets

Sample datasets are generated programmatically by `DataGenerator` and `SortDataGenerator`.  
No manual CSV files are needed; datasets are reproducible (seeded `Random`).

---

## Known Limitations

- `addProduct()` uses an O(n) right-shift strategy. For very large arrays (n > 1M),
  a balanced BST or skip list would be more appropriate.
- Quick Sort degrades to O(n²) when all elements are identical, even with median-of-three.
  A three-way partition (Dutch National Flag) resolves this and is noted in the report.
- Benchmark times are JVM-dependent; run on dedicated hardware for reliable results.

---

## References

1. Cormen, T.H. et al. *Introduction to Algorithms* (CLRS) – 4th Edition  
2. Sedgewick, R. & Wayne, K. *Algorithms* – 4th Edition  
3. Java Documentation: https://docs.oracle.com/en/java/  
4. JUnit 5 User Guide: https://junit.org/junit5/docs/current/user-guide/
