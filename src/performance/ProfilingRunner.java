
package performance;

import java.util.ArrayList;
import java.util.Locale;
import java.util.Scanner;

import basic.BasicAnalysis;
import optimized.OptimizedAnalysis;
import model.AccidentRecord;
import parser.CSVLoader;
import util.InputValidator;

public class ProfilingRunner {

    private static final int WARMUP_ITERATIONS = 5;
    private static final int PROFILE_ITERATIONS = 200;

    @SuppressWarnings("unused")
    private static volatile Object resultSink;

    public static void main(String[] args) {

        try (Scanner scanner = new Scanner(System.in)) {

            System.out.println(
                    "==========================================");

            System.out.println(
                    " SKYANALYTICS - CONTROLLED PROFILING");

            System.out.println(
                    "==========================================");

            // Load dataset
            String filePath = InputValidator.readText(
                    scanner,
                    "Enter CSV file path: ");

            CSVLoader loader = new CSVLoader();

            ArrayList<AccidentRecord> records =
                    loader.loadData(filePath);

            if (records.isEmpty()) {

                System.out.println("No records available.");
                return;
            }

            System.out.println(
                    "\nTotal records: " + records.size());

            // Select implementation
            System.out.println("\nSelect implementation:");
            System.out.println("1. Basic implementation");
            System.out.println("2. Optimized implementation");

            int version = InputValidator.readRange(
                    scanner,
                    "Enter choice: ",
                    1, 2);

            // Select profiling operation
            System.out.println("\nSelect profiling operation:");
            System.out.println("1. Feature F - Aircraft statistics");
            System.out.println("2. Feature G1 - Sort by accidents");
            System.out.println("3. Feature G2 - Sort by fatalities");
            System.out.println("4. Feature H - Weather analysis");

            int feature = InputValidator.readRange(
                    scanner,
                    "Enter choice: ",
                    1, 4);

            // Validate available year range
            BasicAnalysis yearAnalysis =
                    new BasicAnalysis(records);

            ArrayList<Integer> years =
                    yearAnalysis.getDistinctYears();

            if (years.isEmpty()) {

                System.out.println("No valid years available.");
                return;
            }

            int minimumYear = years.get(0);

            int maximumYear =
                    years.get(years.size() - 1);

            if (maximumYear - minimumYear < 10) {

                System.out.println(
                        "Insufficient year range.");
                return;
            }

            System.out.println(
                    "\nAvailable years: " + years);

            int startYear = InputValidator.readRange(
                    scanner,
                    "Enter starting year: ",
                    minimumYear,
                    maximumYear - 10);

            int endYear = startYear + 10;

            String weather = "";
            String phase = "";

            if (feature == 4) {

                weather = InputValidator.readText(
                        scanner,
                        "Enter weather condition "
                        + "(blank for all): ");

                phase = InputValidator.readText(
                        scanner,
                        "Enter flight phase "
                        + "(blank for all): ");
            }

            // Initialize only the selected implementation
            BasicAnalysis basic = null;
            OptimizedAnalysis optimized = null;

            if (version == 1) {

                basic = new BasicAnalysis(records);

            } else {

                optimized = new OptimizedAnalysis(records);
            }

            String versionName = version == 1
                    ? "Basic"
                    : "Optimized";

            System.out.println(
                    "\n==========================================");

            System.out.println(" PROFILING CONFIGURATION");

            System.out.println(
                    "==========================================");

            System.out.println(
                    "Implementation: " + versionName);

            System.out.println(
                    "Feature: " + getFeatureName(feature));

            System.out.println(
                    "Dataset records: " + records.size());

            System.out.println(
                    "Period: " + startYear + " - " + endYear);

            System.out.println(
                    "Warm-up iterations: " + WARMUP_ITERATIONS);

            System.out.println(
                    "Profiling iterations: " + PROFILE_ITERATIONS);

            // Warm up JVM before profiling
            System.out.println("\nWarming up JVM...");

            for (int i = 0; i < WARMUP_ITERATIONS; i++) {

                if (version == 1) {

                    resultSink = executeBasic(
                            basic,
                            feature,
                            startYear,
                            endYear,
                            weather,
                            phase);

                } else {

                    resultSink = executeOptimized(
                            optimized,
                            feature,
                            startYear,
                            endYear,
                            weather,
                            phase);
                }
            }

            resultSink = null;

            System.out.println("Warm-up completed.");

            // Wait for VisualVM connection
            System.out.println(
                    "\nApplication is ready for profiling.");

            System.out.println(
                    "1. Open VisualVM.");

            System.out.println(
                    "2. Connect to performance.ProfilingRunner.");

            System.out.println(
                    "3. Open Sampler and start CPU sampling.");

            System.out.println(
                    "4. Return here and press ENTER.");

            scanner.nextLine();

            System.out.println(
                    "\nControlled profiling started...");

            long startTime = System.nanoTime();

            // Execute identical workload repeatedly
            for (int i = 0; i < PROFILE_ITERATIONS; i++) {

                if (version == 1) {

                    resultSink = executeBasic(
                            basic,
                            feature,
                            startYear,
                            endYear,
                            weather,
                            phase);

                } else {

                    resultSink = executeOptimized(
                            optimized,
                            feature,
                            startYear,
                            endYear,
                            weather,
                            phase);
                }
            }

            long endTime = System.nanoTime();

            double totalTime =
                    (endTime - startTime) / 1_000_000.0;

            double averageTime =
                    totalTime / PROFILE_ITERATIONS;

            System.out.println(
                    "\n==========================================");

            System.out.println(" PROFILING COMPLETED");

            System.out.println(
                    "==========================================");

            System.out.println(
                    "Implementation: " + versionName);

            System.out.println(
                    "Feature: " + getFeatureName(feature));

            System.out.println(
                    "Iterations: " + PROFILE_ITERATIONS);

            System.out.printf(
                    Locale.ROOT,
                    "Total execution time: %.6f ms%n",
                    totalTime);

            System.out.printf(
                    Locale.ROOT,
                    "Average execution time: %.6f ms%n",
                    averageTime);

            System.out.println(
                    "\nStop CPU sampling in VisualVM.");

            System.out.println(
                    "Capture your profiling snapshot.");

            System.out.println(
                    "Press ENTER to terminate the application.");

            // Keep JVM alive for evidence collection
            scanner.nextLine();

            System.out.println("Application terminated.");

        } catch (Exception e) {

            System.out.println(
                    "Profiling error: " + e.getMessage());

            e.printStackTrace();
        }
    }

    // Execute basic implementation
    private static Object executeBasic(
            BasicAnalysis basic,
            int feature,
            int startYear,
            int endYear,
            String weather,
            String phase) {

        return switch (feature) {

            case 1 -> basic.getHighestAccidentAircraft(
                    startYear, endYear);

            case 2 -> basic.sortAircraftStatistics(
                    startYear, endYear, false);

            case 3 -> basic.sortAircraftStatistics(
                    startYear, endYear, true);

            case 4 -> basic.analyseWeatherAndPhase(
                    startYear, endYear, weather, phase);

            default -> throw new IllegalArgumentException(
                    "Invalid profiling feature.");
        };
    }

    // Execute optimized implementation
    private static Object executeOptimized(
            OptimizedAnalysis optimized,
            int feature,
            int startYear,
            int endYear,
            String weather,
            String phase) {

        return switch (feature) {

            case 1 -> optimized.getHighestAccidentAircraft(
                    startYear, endYear);

            case 2 -> optimized.sortAircraftStatistics(
                    startYear, endYear, false);

            case 3 -> optimized.sortAircraftStatistics(
                    startYear, endYear, true);

            case 4 -> optimized.analyseWeatherAndPhase(
                    startYear, endYear, weather, phase);

            default -> throw new IllegalArgumentException(
                    "Invalid profiling feature.");
        };
    }

    // Return selected feature name
    private static String getFeatureName(int feature) {

        return switch (feature) {

            case 1 -> "F - Highest accident aircraft";

            case 2 -> "G1 - Sort by accident count";

            case 3 -> "G2 - Sort by fatality count";

            case 4 -> "H - Weather and phase analysis";

            default -> "Unknown feature";
        };
    }
}
