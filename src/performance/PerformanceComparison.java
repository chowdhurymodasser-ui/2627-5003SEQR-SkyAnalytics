
package performance;

import java.io.PrintWriter;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Scanner;
import java.util.function.Supplier;

import basic.BasicAnalysis;
import optimized.OptimizedAnalysis;
import model.AccidentRecord;
import parser.CSVLoader;
import util.InputValidator;

public class PerformanceComparison {

    // Benchmark configuration
    private static final int WARMUP_ITERATIONS = 5;
    private static final int TEST_ITERATIONS = 20;

    // Prevent benchmark results from being discarded
    @SuppressWarnings("unused")
    private static volatile Object resultSink;
    // Store benchmark measurements
    private record Measurement(
            double mean,
            double median,
            double minimum,
            double maximum) {}

    // Store comparison results
    private record ComparisonResult(
            String feature,
            Measurement basic,
            Measurement optimized,
            int basicCount,
            int optimizedCount) {

        public double speedup() {

            return optimized.median() > 0
                    ? basic.median() / optimized.median()
                    : Double.NaN;
        }
    }

    // ==========================================
    // MAIN METHOD
    // ==========================================

    public static void main(String[] args) {

        try (Scanner scanner = new Scanner(System.in)) {

            System.out.println(
                    "==========================================");

            System.out.println(
                    " SKYANALYTICS - PERFORMANCE COMPARISON");

            System.out.println(
                    "==========================================");

            String filePath = InputValidator.readText(
                    scanner,
                    "Enter CSV file path: ");

            // Load the same dataset for both versions
            long loadStart = System.nanoTime();

            CSVLoader loader = new CSVLoader();

            ArrayList<AccidentRecord> records =
                    loader.loadData(filePath);

            long loadEnd = System.nanoTime();

            if (records.isEmpty()) {

                System.out.println(
                        "No records available for benchmarking.");

                return;
            }

            double loadingTime =
                    (loadEnd - loadStart) / 1_000_000.0;

            System.out.println(
                    "\nTotal records: " + records.size());

            System.out.printf(
                    "CSV loading time: %.6f ms%n",
                    loadingTime);

            // Initialize basic implementation
            long basicStart = System.nanoTime();

            BasicAnalysis basic =
                    new BasicAnalysis(records);

            long basicEnd = System.nanoTime();

            double basicInitialization =
                    (basicEnd - basicStart) / 1_000_000.0;

            // Initialize optimized implementation
            long optimizedStart = System.nanoTime();

            OptimizedAnalysis optimized =
                    new OptimizedAnalysis(records);

            long optimizedEnd = System.nanoTime();

            double optimizedInitialization =
                    (optimizedEnd - optimizedStart)
                    / 1_000_000.0;

            System.out.printf(
                    "Basic initialization: %.6f ms%n",
                    basicInitialization);

            System.out.printf(
                    "Optimized initialization: %.6f ms%n",
                    optimizedInitialization);

            // Obtain available years and phases
            ArrayList<Integer> years =
                    basic.getDistinctYears();

            ArrayList<String> phases =
                    basic.getDistinctFlightPhases();

            if (years.isEmpty() || phases.isEmpty()) {

                System.out.println(
                        "Insufficient data for benchmarking.");

                return;
            }

            System.out.println(
                    "\nAvailable years: " + years);

            int selectedYear;

            while (true) {

                selectedYear = InputValidator.readInteger(
                        scanner,
                        "Enter benchmark year: ");

                if (years.contains(selectedYear)) {
                    break;
                }

                System.out.println("Invalid year.");
            }

            final int searchYear = selectedYear;

            System.out.println(
                    "\nAvailable phases: " + phases);

            String selectedPhase;

            while (true) {

                selectedPhase = InputValidator.readText(
                        scanner,
                        "Enter benchmark flight phase: ")
                        .toUpperCase(Locale.ROOT);

                if (phases.contains(selectedPhase)) {
                    break;
                }

                System.out.println("Invalid flight phase.");
            }

            final String phase = selectedPhase;

            int minimumYear = years.get(0);

            int maximumYear =
                    years.get(years.size() - 1);

            if (maximumYear - minimumYear < 10) {

                System.out.println(
                        "Insufficient year range.");

                return;
            }

            final int startYear =
                    InputValidator.readRange(
                            scanner,
                            "Enter period starting year: ",
                            minimumYear,
                            maximumYear - 10);

            final int endYear = startYear + 10;

            final int category =
                    InputValidator.readRange(
                            scanner,
                            "Enter accident category (1-4): ",
                            1, 4);

            final String make =
                    InputValidator.readText(
                            scanner,
                            "Enter aircraft make "
                            + "(blank for all): ");

            final String model =
                    InputValidator.readText(
                            scanner,
                            "Enter aircraft model "
                            + "(blank for all): ");

            final String weather =
                    InputValidator.readText(
                            scanner,
                            "Enter weather condition "
                            + "(blank for all): ");

            ArrayList<ComparisonResult> results =
                    new ArrayList<>();

            System.out.println(
                    "\nStarting performance benchmarks...");

            System.out.println(
                    "Warm-up iterations: "
                    + WARMUP_ITERATIONS);

            System.out.println(
                    "Measured iterations: "
                    + TEST_ITERATIONS);

            // ======================================
            // FEATURE A
            // ======================================

            results.add(compare(
                    "A - Distinct years",
                    basic::getDistinctYears,
                    optimized::getDistinctYears));

            // ======================================
            // FEATURE B
            // ======================================

            results.add(compare(
                    "B - Flight phases",
                    basic::getDistinctFlightPhases,
                    optimized::getDistinctFlightPhases));

            // ======================================
            // FEATURE C
            // ======================================

            results.add(compare(
                    "C - Year and phase search",
                    () -> basic.filterByYearAndPhase(
                            searchYear, phase),
                    () -> optimized.filterByYearAndPhase(
                            searchYear, phase)));

            // ======================================
            // FEATURE D
            // ======================================

            results.add(compare(
                    "D - Accident classification",
                    () -> basic.classifyAccidents(
                            category),
                    () -> optimized.classifyAccidents(
                            category)));

            // ======================================
            // FEATURE E
            // ======================================

            results.add(compare(
                    "E - Advanced filtering",
                    () -> basic.filterAccidents(
                            category,
                            startYear,
                            endYear,
                            phase,
                            make,
                            model),
                    () -> optimized.filterAccidents(
                            category,
                            startYear,
                            endYear,
                            phase,
                            make,
                            model)));

            // ======================================
            // FEATURE F
            // ======================================

            results.add(compare(
                    "F - Highest accident aircraft",
                    () -> basic.getHighestAccidentAircraft(
                            startYear, endYear),
                    () -> optimized.getHighestAccidentAircraft(
                            startYear, endYear)));

            // ======================================
            // FEATURE G1
            // Sort by accident count
            // ======================================

            results.add(compare(
                    "G1 - Sort by accidents",
                    () -> basic.sortAircraftStatistics(
                            startYear, endYear, false),
                    () -> optimized.sortAircraftStatistics(
                            startYear, endYear, false)));

            // ======================================
            // FEATURE G2
            // Sort by fatality count
            // ======================================

            results.add(compare(
                    "G2 - Sort by fatalities",
                    () -> basic.sortAircraftStatistics(
                            startYear, endYear, true),
                    () -> optimized.sortAircraftStatistics(
                            startYear, endYear, true)));

            // ======================================
            // FEATURE H
            // ======================================

            results.add(compare(
                    "H - Weather and phase analysis",
                    () -> basic.analyseWeatherAndPhase(
                            startYear,
                            endYear,
                            weather,
                            phase),
                    () -> optimized.analyseWeatherAndPhase(
                            startYear,
                            endYear,
                            weather,
                            phase)));

            // Display final results
            displayResults(results);

            // Export measurements
            exportResults(
                    results,
                    records.size(),
                    loadingTime,
                    basicInitialization,
                    optimizedInitialization,
                    searchYear,
                    startYear,
                    endYear,
                    category,
                    phase,
                    make,
                    model,
                    weather);

            System.out.println(
                    "\nPerformance comparison completed.");

        } catch (Exception e) {

            System.out.println(
                    "Benchmark error: " + e.getMessage());

            e.printStackTrace();
        }
    }

    // ==========================================
    // COMPARE BASIC AND OPTIMIZED OPERATIONS
    // ==========================================

    private static ComparisonResult compare(
            String feature,
            Supplier<? extends List<?>> basicOperation,
            Supplier<? extends List<?>> optimizedOperation) {

        System.out.println(
                "\nBenchmarking: " + feature);

        // Preliminary result count validation
        int basicCount =
                basicOperation.get().size();

        int optimizedCount =
                optimizedOperation.get().size();

        if (basicCount == optimizedCount) {

            System.out.println(
                    "Result count validation: PASSED");

        } else {

            System.out.println(
                    "Result count validation: FAILED");

            System.out.println(
                    "Basic count: " + basicCount);

            System.out.println(
                    "Optimized count: " + optimizedCount);
        }

        // JVM warm-up
        for (int i = 0;
                i < WARMUP_ITERATIONS; i++) {

            resultSink = basicOperation.get();

            resultSink = optimizedOperation.get();
        }

        double[] basicTimes =
                new double[TEST_ITERATIONS];

        double[] optimizedTimes =
                new double[TEST_ITERATIONS];

        // Alternate execution order to reduce order bias
        for (int i = 0;
                i < TEST_ITERATIONS; i++) {

            if (i % 2 == 0) {

                basicTimes[i] =
                        measureOperation(basicOperation);

                optimizedTimes[i] =
                        measureOperation(optimizedOperation);

            } else {

                optimizedTimes[i] =
                        measureOperation(optimizedOperation);

                basicTimes[i] =
                        measureOperation(basicOperation);
            }
        }

        Measurement basicMeasurement =
                calculateStatistics(basicTimes);

        Measurement optimizedMeasurement =
                calculateStatistics(optimizedTimes);

        ComparisonResult result =
                new ComparisonResult(
                        feature,
                        basicMeasurement,
                        optimizedMeasurement,
                        basicCount,
                        optimizedCount);

        System.out.printf(
                "Basic median: %.6f ms%n",
                basicMeasurement.median());

        System.out.printf(
                "Optimized median: %.6f ms%n",
                optimizedMeasurement.median());

        System.out.printf(
                "Speedup: %.2fx%n",
                result.speedup());

        return result;
    }

    // ==========================================
    // MEASURE SINGLE OPERATION
    // ==========================================

    private static double measureOperation(
            Supplier<? extends List<?>> operation) {

        long start = System.nanoTime();

        resultSink = operation.get();

        long end = System.nanoTime();

        return (end - start) / 1_000_000.0;
    }

    // ==========================================
    // CALCULATE BENCHMARK STATISTICS
    // ==========================================

    private static Measurement calculateStatistics(
            double[] times) {

        double[] sorted = times.clone();

        Arrays.sort(sorted);

        double sum = 0;

        for (double time : sorted) {

            sum += time;
        }

        double mean = sum / sorted.length;

        double median;

        int middle = sorted.length / 2;

        if (sorted.length % 2 == 0) {

            median =
                    (sorted[middle - 1]
                    + sorted[middle]) / 2.0;

        } else {

            median = sorted[middle];
        }

        double minimum = sorted[0];

        double maximum =
                sorted[sorted.length - 1];

        return new Measurement(
                mean,
                median,
                minimum,
                maximum);
    }

    // ==========================================
    // DISPLAY FINAL COMPARISON TABLE
    // ==========================================

    private static void displayResults(
            ArrayList<ComparisonResult> results) {

        System.out.println(
                "\n==========================================");

        System.out.println(
                " FINAL PERFORMANCE COMPARISON");

        System.out.println(
                "==========================================");

        System.out.printf(
                "%-35s %14s %14s %12s %10s%n",
                "Feature",
                "Basic (ms)",
                "Optimized (ms)",
                "Speedup",
                "Counts");

        System.out.println("-".repeat(92));

        for (ComparisonResult result : results) {

            String validation =
                    result.basicCount()
                    == result.optimizedCount()
                    ? "MATCH"
                    : "MISMATCH";

            System.out.printf(
                    Locale.ROOT,
                    "%-35s %14.6f %14.6f %11.2fx %10s%n",
                    result.feature(),
                    result.basic().median(),
                    result.optimized().median(),
                    result.speedup(),
                    validation);
        }

        System.out.println("-".repeat(92));

        System.out.println(
                "Times represent median execution time.");

        System.out.println(
                "Speedup above 1 means optimized is faster.");

        System.out.println(
                "Speedup below 1 means basic is faster.");
    }

    // ==========================================
    // EXPORT RESULTS TO CSV
    // ==========================================

    private static void exportResults(
            ArrayList<ComparisonResult> results,
            int recordCount,
            double loadingTime,
            double basicInitialization,
            double optimizedInitialization,
            int searchYear,
            int startYear,
            int endYear,
            int category,
            String phase,
            String make,
            String model,
            String weather) throws Exception {

        Path directory = Path.of("results");

        Files.createDirectories(directory);

        Path outputFile =
                directory.resolve(
                        "performance_comparison.csv");

        try (PrintWriter writer =
                new PrintWriter(
                        Files.newBufferedWriter(outputFile))) {

            writer.println(
                    "Feature,"
                    + "BasicMeanMs,"
                    + "BasicMedianMs,"
                    + "BasicMinMs,"
                    + "BasicMaxMs,"
                    + "OptimizedMeanMs,"
                    + "OptimizedMedianMs,"
                    + "OptimizedMinMs,"
                    + "OptimizedMaxMs,"
                    + "Speedup,"
                    + "BasicCount,"
                    + "OptimizedCount,"
                    + "CountValidation");

            for (ComparisonResult result : results) {

                writer.printf(
                        Locale.ROOT,
                        "%s,%.6f,%.6f,%.6f,%.6f,"
                        + "%.6f,%.6f,%.6f,%.6f,"
                        + "%.4f,%d,%d,%s%n",

                        result.feature(),

                        result.basic().mean(),
                        result.basic().median(),
                        result.basic().minimum(),
                        result.basic().maximum(),

                        result.optimized().mean(),
                        result.optimized().median(),
                        result.optimized().minimum(),
                        result.optimized().maximum(),

                        result.speedup(),

                        result.basicCount(),
                        result.optimizedCount(),

                        result.basicCount()
                        == result.optimizedCount()
                        ? "MATCH"
                        : "MISMATCH");
            }
        }

        // Export benchmark configuration
        Path informationFile =
                directory.resolve(
                        "benchmark_information.txt");

        try (PrintWriter writer =
                new PrintWriter(
                        Files.newBufferedWriter(
                                informationFile))) {

            writer.println(
                    "SkyAnalytics Benchmark Information");

            writer.println(
                    "Total records: " + recordCount);

            writer.println(
                    "Java version: "
                    + System.getProperty("java.version"));

            writer.println(
                    "Operating system: "
                    + System.getProperty("os.name"));

            writer.println(
                    "Available processors: "
                    + Runtime.getRuntime()
                    .availableProcessors());

            writer.println(
                    "Warm-up iterations: "
                    + WARMUP_ITERATIONS);

            writer.println(
                    "Measured iterations: "
                    + TEST_ITERATIONS);

            writer.println(
                    "Search year: " + searchYear);

            writer.println(
                    "Period: "
                    + startYear + " - " + endYear);

            writer.println(
                    "Category: " + category);

            writer.println(
                    "Flight phase: " + phase);

            writer.println(
                    "Aircraft make: " + make);

            writer.println(
                    "Aircraft model: " + model);

            writer.println(
                    "Weather condition: " + weather);

            writer.printf(
                    Locale.ROOT,
                    "CSV loading time: %.6f ms%n",
                    loadingTime);

            writer.printf(
                    Locale.ROOT,
                    "Basic initialization: %.6f ms%n",
                    basicInitialization);

            writer.printf(
                    Locale.ROOT,
                    "Optimized initialization: %.6f ms%n",
                    optimizedInitialization);
        }

        System.out.println(
                "\nResults exported successfully:");

        System.out.println(
                outputFile.toAbsolutePath());

        System.out.println(
                informationFile.toAbsolutePath());
    }
}
