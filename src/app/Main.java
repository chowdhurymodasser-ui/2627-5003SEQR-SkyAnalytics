
package app;

import java.util.ArrayList;
import java.util.Scanner;
import java.util.Locale;

import basic.BasicAnalysis;
import model.AccidentRecord;
import model.AircraftStatistics;
import model.WeatherStatistics;
import parser.CSVLoader;
import util.InputValidator;

public class Main {

    public static void main(String[] args) {

        System.out.println("========================================");
        System.out.println("    AIR ACCIDENT DATA ANALYSIS SYSTEM");
        System.out.println("========================================");
        System.out.println("Group: SkyAnalytics");
        System.out.println("Module: 5003SEQR");
        System.out.println("Version: Basic Implementation");
        System.out.println("========================================");

        try (Scanner scanner = new Scanner(System.in)) {

            String filePath = InputValidator.readText(
                    scanner, "Enter CSV file path: ");

            CSVLoader loader = new CSVLoader();

            System.out.println("\nLoading dataset...");

            long startTime = System.nanoTime();

            ArrayList<AccidentRecord> records =
                    loader.loadData(filePath);

            long endTime = System.nanoTime();

            System.out.println("\nDataset loaded successfully.");
            System.out.println("Records stored: " + records.size());

            System.out.printf(
                    "Loading time: %.2f milliseconds%n",
                    (endTime - startTime) / 1_000_000.0);

            if (records.isEmpty()) {
                System.out.println("No valid records available.");
                return;
            }

            // Create basic analysis object
            BasicAnalysis analysis = new BasicAnalysis(records);

            boolean running = true;

            // Continue until the user chooses Exit
            while (running) {

                displayMenu();

                int choice = InputValidator.readRange(
                        scanner, "Enter your choice: ", 0, 8);

                switch (choice) {

                    case 1:
                        featureA(analysis);
                        break;

                    case 2:
                        featureB(analysis);
                        break;

                    case 3:
                        featureC(scanner, analysis);
                        break;

                    case 4:
                        featureD(scanner, analysis);
                        break;

                    case 5:
                        featureE(scanner, analysis);
                        break;

                    case 6:
                        featureF(scanner, analysis);
                        break;

                    case 7:
                        featureG(scanner, analysis);
                        break;

                    case 8:
                        featureH(scanner, analysis);
                        break;

                    case 0:
                        running = false;

                        System.out.println(
                                "\nThank you for using SkyAnalytics.");

                        System.out.println(
                                "Application closed successfully.");
                        break;
                }
            }

        } catch (Exception e) {

            System.out.println("\nApplication error.");
            System.out.println("Reason: " + e.getMessage());
        }
    }

    // ==========================================
    // MAIN MENU
    // ==========================================

    private static void displayMenu() {

        System.out.println("\n========================================");
        System.out.println("              MAIN MENU");
        System.out.println("========================================");

        System.out.println("1. Feature A - Distinct event years");
        System.out.println("2. Feature B - Distinct flight phases");
        System.out.println("3. Feature C - Filter reports");
        System.out.println("4. Feature D - Injury classifications");
        System.out.println("5. Feature E - Advanced filtering");
        System.out.println("6. Feature F - Highest accident aircraft");
        System.out.println("7. Feature G - Sort aircraft statistics");
        System.out.println("8. Feature H - Weather and phase analysis");
        System.out.println("0. Exit");

        System.out.println("========================================");
    }

    // ==========================================
    // FEATURE A: DISTINCT EVENT YEARS
    // ==========================================

    private static void featureA(BasicAnalysis analysis) {

        System.out.println("\nFEATURE A: DISTINCT EVENT YEARS");
        System.out.println("========================================");

        long start = System.nanoTime();

        ArrayList<Integer> years =
                analysis.getDistinctYears();

        long end = System.nanoTime();

        for (Integer year : years) {
            System.out.println(year);
        }

        System.out.println("----------------------------------------");

        System.out.println(
                "Total distinct years: " + years.size());

        printExecutionTime(start, end);
    }

    // ==========================================
    // FEATURE B: DISTINCT FLIGHT PHASES
    // ==========================================

    private static void featureB(BasicAnalysis analysis) {

        System.out.println("\nFEATURE B: DISTINCT FLIGHT PHASES");
        System.out.println("========================================");

        long start = System.nanoTime();

        ArrayList<String> phases =
                analysis.getDistinctFlightPhases();

        long end = System.nanoTime();

        for (String phase : phases) {
            System.out.println(phase);
        }

        System.out.println("----------------------------------------");

        System.out.println(
                "Total distinct phases: " + phases.size());

        printExecutionTime(start, end);
    }

    // ==========================================
    // FEATURE C: FILTER BY YEAR AND PHASE
    // ==========================================

    private static void featureC(
            Scanner scanner, BasicAnalysis analysis) {

        System.out.println("\nFEATURE C: FILTER REPORTS");
        System.out.println("========================================");

        ArrayList<Integer> years =
                analysis.getDistinctYears();

        if (years.isEmpty()) {
            System.out.println("No event years available.");
            return;
        }

        System.out.println("Available years: " + years);

        int year;

        while (true) {

            year = InputValidator.readInteger(
                    scanner, "Enter event year: ");

            if (years.contains(year)) {
                break;
            }

            System.out.println(
                    "Invalid year. Select an available year.");
        }

        ArrayList<String> phases =
                analysis.getDistinctFlightPhases();

        if (phases.isEmpty()) {
            System.out.println("No flight phases available.");
            return;
        }

        String phase = readPhase(scanner, phases, false);

        long start = System.nanoTime();

        ArrayList<AccidentRecord> results =
                analysis.filterByYearAndPhase(year, phase);

        long end = System.nanoTime();

        System.out.println("\nSelected year: " + year);
        System.out.println("Selected phase: " + phase);

        printExecutionTime(start, end);

        displayReports(results);
    }

    // ==========================================
    // FEATURE D: INJURY CLASSIFICATIONS
    // ==========================================

    private static void featureD(
            Scanner scanner, BasicAnalysis analysis) {

        System.out.println("\nFEATURE D: INJURY CLASSIFICATIONS");
        System.out.println("========================================");

        int category = readCategory(scanner);

        long start = System.nanoTime();

        ArrayList<AccidentRecord> results =
                analysis.classifyAccidents(category);

        long end = System.nanoTime();

        printExecutionTime(start, end);

        offerReportListing(scanner, results);
    }

    // ==========================================
    // FEATURE E: ADVANCED FILTERING
    // ==========================================

    private static void featureE(
            Scanner scanner, BasicAnalysis analysis) {

        System.out.println("\nFEATURE E: ADVANCED FILTERING");
        System.out.println("========================================");

        int category = readCategory(scanner);

        int startYear = readStartYear(scanner, analysis);

        if (startYear == -1) {
            return;
        }

        int endYear = startYear + 10;

        String phase = readPhase(
                scanner,
                analysis.getDistinctFlightPhases(),
                true);

        String make = InputValidator.readText(
                scanner, "Aircraft make (blank for all): ");

        String model = InputValidator.readText(
                scanner, "Aircraft model (blank for all): ");

        long start = System.nanoTime();

        ArrayList<AccidentRecord> results =
                analysis.filterAccidents(
                        category,
                        startYear,
                        endYear,
                        phase,
                        make,
                        model);

        long end = System.nanoTime();

        System.out.println("\nFILTER RESULTS");
        System.out.println("----------------------------------------");

        System.out.println(
                "Period: " + startYear + "-" + endYear);

        System.out.println(
                "Phase: " + (phase.isEmpty() ? "ALL" : phase));

        System.out.println(
                "Make: " + (make.isEmpty() ? "ALL" : make));

        System.out.println(
                "Model: " + (model.isEmpty() ? "ALL" : model));

        printExecutionTime(start, end);

        offerReportListing(scanner, results);
    }

    // ==========================================
    // FEATURE F: HIGHEST ACCIDENT AIRCRAFT
    // ==========================================

    private static void featureF(
            Scanner scanner, BasicAnalysis analysis) {

        System.out.println("\nFEATURE F: HIGHEST ACCIDENT AIRCRAFT");
        System.out.println("========================================");

        int startYear = readStartYear(scanner, analysis);

        if (startYear == -1) {
            return;
        }

        int endYear = startYear + 10;

        long start = System.nanoTime();

        ArrayList<AircraftStatistics> results =
                analysis.getHighestAccidentAircraft(
                        startYear, endYear);

        long end = System.nanoTime();

        System.out.println(
                "\nPeriod: " + startYear + "-" + endYear);

        if (results.isEmpty()) {

            System.out.println("No matching aircraft found.");

        } else {

            System.out.println(
                    "Aircraft with the highest accident count:");

            for (AircraftStatistics aircraft : results) {
                System.out.println(aircraft);
            }
        }

        printExecutionTime(start, end);
    }

    // ==========================================
    // FEATURE G: SORT AIRCRAFT STATISTICS
    // ==========================================

    private static void featureG(
            Scanner scanner, BasicAnalysis analysis) {

        System.out.println("\nFEATURE G: SORT AIRCRAFT STATISTICS");
        System.out.println("========================================");

        int startYear = readStartYear(scanner, analysis);

        if (startYear == -1) {
            return;
        }

        int endYear = startYear + 10;

        System.out.println("\n1. Sort by accident count");
        System.out.println("2. Sort by fatality count");
        System.out.println("3. Display both rankings");

        int choice = InputValidator.readRange(
                scanner, "Choose sorting option: ", 1, 3);

        System.out.println(
                "\nPeriod: " + startYear + "-" + endYear);

        if (choice == 1 || choice == 3) {

            long start = System.nanoTime();

            ArrayList<AircraftStatistics> results =
                    analysis.sortAircraftStatistics(
                            startYear, endYear, false);

            long end = System.nanoTime();

            System.out.println("\nSORTED BY ACCIDENT COUNT");
            System.out.println("----------------------------------------");

            displayAircraftStatistics(results);

            printExecutionTime(start, end);
        }

        if (choice == 2 || choice == 3) {

            long start = System.nanoTime();

            ArrayList<AircraftStatistics> results =
                    analysis.sortAircraftStatistics(
                            startYear, endYear, true);

            long end = System.nanoTime();

            System.out.println("\nSORTED BY KNOWN FATALITY COUNT");
            System.out.println("----------------------------------------");

            displayAircraftStatistics(results);

            printExecutionTime(start, end);
        }
    }

    // ==========================================
    // FEATURE H: WEATHER AND FLIGHT PHASE
    // ==========================================

    private static void featureH(
            Scanner scanner, BasicAnalysis analysis) {

        System.out.println("\nFEATURE H: WEATHER AND PHASE ANALYSIS");
        System.out.println("========================================");

        int startYear = readStartYear(scanner, analysis);

        if (startYear == -1) {
            return;
        }

        int endYear = startYear + 10;

        String weather = InputValidator.readText(
                scanner, "Weather condition (blank for all): ");

        String phase = readPhase(
                scanner,
                analysis.getDistinctFlightPhases(),
                true);

        long start = System.nanoTime();

        ArrayList<WeatherStatistics> results =
                analysis.analyseWeatherAndPhase(
                        startYear, endYear, weather, phase);

        long end = System.nanoTime();

        System.out.println("\nWEATHER AND PHASE ANALYSIS RESULTS");
        System.out.println("----------------------------------------");

        System.out.println(
                "Period: " + startYear + "-" + endYear);

        if (results.isEmpty()) {

            System.out.println("No matching results found.");

        } else {

            for (WeatherStatistics item : results) {
                System.out.println(item);
            }
        }

        System.out.println(
                "Total matching groups: " + results.size());

        printExecutionTime(start, end);
    }

    // ==========================================
    // HELPER METHOD: INJURY CATEGORY
    // ==========================================

    private static int readCategory(Scanner scanner) {

        System.out.println("\nINJURY CLASSIFICATIONS");
        System.out.println("----------------------------------------");

        System.out.println("1. Everyone aboard died");
        System.out.println("2. Fatal, survivors >= fatalities");
        System.out.println("3. Nonfatal with serious or minor injuries");
        System.out.println("4. No fatalities or injuries");

        return InputValidator.readRange(
                scanner, "Select category: ", 1, 4);
    }

    // ==========================================
    // HELPER METHOD: VALIDATE FLIGHT PHASE
    // ==========================================

    private static String readPhase(
            Scanner scanner,
            ArrayList<String> phases,
            boolean optional) {

        System.out.println("\nAvailable phases: " + phases);

        while (true) {

            String phase = InputValidator.readText(
                    scanner,
                    optional
                        ? "Enter phase (blank for all): "
                        : "Enter phase: ")
                    .toUpperCase(Locale.ROOT);

            if (optional && phase.isEmpty()) {
                return phase;
            }

            if (phases.contains(phase)) {
                return phase;
            }

            System.out.println(
                    "Invalid phase. Select an available phase.");
        }
    }

    // ==========================================
    // HELPER METHOD: VALIDATE YEAR PERIOD
    // ==========================================

    private static int readStartYear(
            Scanner scanner, BasicAnalysis analysis) {

        ArrayList<Integer> years =
                analysis.getDistinctYears();

        if (years.isEmpty()) {

            System.out.println("No valid years available.");
            return -1;
        }

        int minimum = years.get(0);
        int maximum = years.get(years.size() - 1);

        if (maximum - minimum < 10) {

            System.out.println(
                    "Dataset does not cover a ten-year period.");

            return -1;
        }

        System.out.println(
                "\nAvailable year range: "
                + minimum + "-" + maximum);

        while (true) {

            int startYear = InputValidator.readRange(
                    scanner,
                    "Enter starting year: ",
                    minimum,
                    maximum - 10);

            int endYear = startYear + 10;

            boolean containsData = false;

            for (Integer year : years) {

                if (year >= startYear && year <= endYear) {
                    containsData = true;
                    break;
                }
            }

            if (containsData) {

                System.out.println(
                        "Selected period: "
                        + startYear + "-" + endYear);

                return startYear;
            }

            System.out.println(
                    "No data available in this period. Try again.");
        }
    }

    // ==========================================
    // HELPER METHOD: OPTIONAL REPORT LISTING
    // ==========================================

    private static void offerReportListing(
            Scanner scanner,
            ArrayList<AccidentRecord> results) {

        System.out.println(
                "\nTotal matching accidents: " + results.size());

        if (results.isEmpty()) {

            System.out.println("No matching accidents found.");
            return;
        }

        boolean display = InputValidator.readYesNo(
                scanner, "Display matching records? (Y/N): ");

        if (display) {
            displayReports(results);
        }
    }

    // ==========================================
    // HELPER METHOD: DISPLAY REPORT DETAILS
    // ==========================================

    private static void displayReports(
            ArrayList<AccidentRecord> results) {

        if (results.isEmpty()) {

            System.out.println("No matching reports found.");
            return;
        }

        int reportNumber = 1;

        for (AccidentRecord record : results) {

            System.out.println("\n========================================");
            System.out.println("REPORT NUMBER: " + reportNumber);
            System.out.println("========================================");

            System.out.println("Event ID: "
                    + record.getEventId());

            System.out.println("Investigation type: "
                    + record.getInvestigationType());

            System.out.println("Accident number: "
                    + record.getAccidentNumber());

            System.out.println("Event date: "
                    + record.getEventDate());

            System.out.println("Location: "
                    + record.getLocation());

            System.out.println("Country: "
                    + record.getCountry());

            System.out.println("Latitude: "
                    + record.getLatitude());

            System.out.println("Longitude: "
                    + record.getLongitude());

            System.out.println("Airport code: "
                    + record.getAirportCode());

            System.out.println("Airport name: "
                    + record.getAirportName());

            System.out.println("Injury severity: "
                    + record.getInjurySeverity());

            System.out.println("Aircraft damage: "
                    + record.getAircraftDamage());

            System.out.println("Aircraft category: "
                    + record.getAircraftCategory());

            System.out.println("Registration number: "
                    + record.getRegistrationNumber());

            System.out.println("Aircraft make: "
                    + record.getMake());

            System.out.println("Aircraft model: "
                    + record.getModel());

            System.out.println("Amateur built: "
                    + record.getAmateurBuilt());

            System.out.println("Number of engines: "
                    + record.getNumberOfEngines());

            System.out.println("Engine type: "
                    + record.getEngineType());

            System.out.println("FAR description: "
                    + record.getFarDescription());

            System.out.println("Schedule: "
                    + record.getSchedule());

            System.out.println("Purpose of flight: "
                    + record.getPurposeOfFlight());

            System.out.println("Air carrier: "
                    + record.getAirCarrier());

            System.out.println("Total fatal injuries: "
                    + record.getTotalFatalInjuries());

            System.out.println("Total serious injuries: "
                    + record.getTotalSeriousInjuries());

            System.out.println("Total minor injuries: "
                    + record.getTotalMinorInjuries());

            System.out.println("Total uninjured: "
                    + record.getTotalUninjured());

            System.out.println("Weather condition: "
                    + record.getWeatherCondition());

            System.out.println("Broad phase of flight: "
                    + record.getBroadPhaseOfFlight());

            System.out.println("Report status: "
                    + record.getReportStatus());

            System.out.println("Publication date: "
                    + record.getPublicationDate());

            reportNumber++;
        }

        System.out.println("\n========================================");

        System.out.println(
                "Total matching reports: " + results.size());

        System.out.println("========================================");
    }

    // ==========================================
    // HELPER METHOD: DISPLAY AIRCRAFT STATISTICS
    // ==========================================

    private static void displayAircraftStatistics(
            ArrayList<AircraftStatistics> results) {

        if (results.isEmpty()) {

            System.out.println("No matching aircraft found.");
            return;
        }

        int rank = 1;

        for (AircraftStatistics aircraft : results) {

            System.out.println(rank + ". " + aircraft);

            rank++;
        }

        System.out.println("----------------------------------------");

        System.out.println(
                "Total aircraft groups: " + results.size());
    }

    // ==========================================
    // HELPER METHOD: EXECUTION TIME
    // ==========================================

    private static void printExecutionTime(
            long start, long end) {

        System.out.printf(
                "Execution time: %.4f milliseconds%n",
                (end - start) / 1_000_000.0);
    }
}
