
package app;

import java.util.ArrayList;
import java.util.Locale;
import java.util.Scanner;

import model.AccidentRecord;
import model.AircraftStatistics;
import model.WeatherStatistics;
import optimized.OptimizedAnalysis;
import parser.CSVLoader;
import util.InputValidator;

public class OptimizedMain {

	// ==========================================
	// MAIN METHOD
	// ==========================================

	public static void main(String[] args) {

		try (Scanner scanner = new Scanner(System.in)) {

			System.out.println("==========================================");
			System.out.println(" SKYANALYTICS - OPTIMIZED IMPLEMENTATION");
			System.out.println("==========================================");

			String filePath = InputValidator.readText(scanner, "Enter CSV file path: ");

			// Measure CSV loading time
			long loadStart = System.nanoTime();

			CSVLoader loader = new CSVLoader();

			ArrayList<AccidentRecord> records = loader.loadData(filePath);

			long loadEnd = System.nanoTime();

			if (records.isEmpty()) {

				System.out.println("No records were loaded.");

				return;
			}

			System.out.println("\nTotal records loaded: " + records.size());

			System.out.printf("CSV loading time: %.4f ms%n", (loadEnd - loadStart) / 1_000_000.0);

			// Measure optimized index construction
			System.out.println("\nBuilding optimized indexes...");

			long indexStart = System.nanoTime();

			OptimizedAnalysis analysis = new OptimizedAnalysis(records);

			long indexEnd = System.nanoTime();

			System.out.println("Indexes built successfully.");

			System.out.printf("Index construction time: %.4f ms%n", (indexEnd - indexStart) / 1_000_000.0);

			System.out.printf("Total initialization time: %.4f ms%n", (indexEnd - loadStart) / 1_000_000.0);

			boolean running = true;

			// Interactive application loop
			while (running) {

				displayMenu();

				int choice = InputValidator.readRange(scanner, "Select an option: ", 0, 8);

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

					System.out.println("\nThank you for using SkyAnalytics.");

					System.out.println("Optimized application terminated.");

					break;

				default:

					System.out.println("Invalid menu option.");
				}
			}

		} catch (Exception e) {

			System.out.println("\nApplication error: " + e.getMessage());
		}
	}

	// ==========================================
	// MAIN MENU
	// ==========================================

	private static void displayMenu() {

		System.out.println("\n==========================================");

		System.out.println(" SKYANALYTICS - OPTIMIZED MAIN MENU");

		System.out.println("==========================================");

		System.out.println("1. Feature A - List distinct years");

		System.out.println("2. Feature B - List flight phases");

		System.out.println("3. Feature C - Reports by year and phase");

		System.out.println("4. Feature D - Accident classification");

		System.out.println("5. Feature E - Advanced accident filtering");

		System.out.println("6. Feature F - Highest accident aircraft");

		System.out.println("7. Feature G - Sort aircraft statistics");

		System.out.println("8. Feature H - Weather and phase analysis");

		System.out.println("0. Exit application");

		System.out.println("==========================================");
	}

	// ==========================================
	// FEATURE A
	// List distinct years
	// ==========================================

	private static void featureA(OptimizedAnalysis analysis) {

		System.out.println("\n--- FEATURE A: DISTINCT YEARS ---");

		long start = System.nanoTime();

		ArrayList<Integer> years = analysis.getDistinctYears();

		long end = System.nanoTime();

		System.out.println("Available years: " + years);

		System.out.println("Total distinct years: " + years.size());

		printExecutionTime(start, end);
	}

	// ==========================================
	// FEATURE B
	// List distinct flight phases
	// ==========================================

	private static void featureB(OptimizedAnalysis analysis) {

		System.out.println("\n--- FEATURE B: FLIGHT PHASES ---");

		long start = System.nanoTime();

		ArrayList<String> phases = analysis.getDistinctFlightPhases();

		long end = System.nanoTime();

		for (String phase : phases) {

			System.out.println(phase);
		}

		System.out.println("\nTotal distinct flight phases: " + phases.size());

		printExecutionTime(start, end);
	}

	// ==========================================
	// FEATURE C
	// Filter reports by year and flight phase
	// ==========================================

	private static void featureC(Scanner scanner, OptimizedAnalysis analysis) {

		System.out.println("\n--- FEATURE C: REPORT SEARCH ---");

		ArrayList<Integer> years = analysis.getDistinctYears();

		if (years.isEmpty()) {

			System.out.println("No valid years are available.");

			return;
		}

		System.out.println("Available years: " + years);

		int year;

		while (true) {

			year = InputValidator.readInteger(scanner, "Enter year: ");

			if (years.contains(year)) {
				break;
			}

			System.out.println("No data available for that year.");
		}

		ArrayList<String> phases = analysis.getDistinctFlightPhases();

		if (phases.isEmpty()) {

			System.out.println("No flight phases are available.");

			return;
		}

		String phase = readPhase(scanner, phases, false);

		long start = System.nanoTime();

		ArrayList<AccidentRecord> results = analysis.filterByYearAndPhase(year, phase);

		long end = System.nanoTime();

		System.out.println("\nSelected year: " + year);

		System.out.println("Selected flight phase: " + phase);

		System.out.println("Matching reports: " + results.size());

		printExecutionTime(start, end);

		displayReports(results);
	}

	// ==========================================
	// FEATURE D
	// Accident classification
	// ==========================================

	private static void featureD(Scanner scanner, OptimizedAnalysis analysis) {

		System.out.println("\n--- FEATURE D: ACCIDENT CLASSIFICATION ---");

		int category = readCategory(scanner);

		long start = System.nanoTime();

		ArrayList<AccidentRecord> results = analysis.classifyAccidents(category);

		long end = System.nanoTime();

		System.out.println("\nSelected category: " + getCategoryName(category));

		printExecutionTime(start, end);

		offerReportListing(scanner, results);
	}

	// ==========================================
	// FEATURE E
	// Advanced accident filtering
	// ==========================================

	private static void featureE(Scanner scanner, OptimizedAnalysis analysis) {

		System.out.println("\n--- FEATURE E: ADVANCED FILTERING ---");

		int category = readCategory(scanner);

		int startYear = readStartYear(scanner, analysis);

		if (startYear == -1) {
			return;
		}

		int endYear = startYear + 10;

		System.out.println("Selected period: " + startYear + " - " + endYear);

		String phase = readPhase(scanner, analysis.getDistinctFlightPhases(), true);

		String make = InputValidator.readText(scanner, "Enter aircraft make (blank for all): ");

		String model = InputValidator.readText(scanner, "Enter aircraft model (blank for all): ");

		long start = System.nanoTime();

		ArrayList<AccidentRecord> results = analysis.filterAccidents(category, startYear, endYear, phase, make, model);

		long end = System.nanoTime();

		System.out.println("\nApplied filters:");

		System.out.println("Category: " + getCategoryName(category));

		System.out.println("Period: " + startYear + " - " + endYear);

		System.out.println("Flight phase: " + displayFilter(phase));

		System.out.println("Aircraft make: " + displayFilter(make));

		System.out.println("Aircraft model: " + displayFilter(model));

		printExecutionTime(start, end);

		offerReportListing(scanner, results);
	}

	// ==========================================
	// FEATURE F
	// Aircraft with highest accident count
	// ==========================================

	private static void featureF(Scanner scanner, OptimizedAnalysis analysis) {

		System.out.println("\n--- FEATURE F: HIGHEST ACCIDENT AIRCRAFT ---");

		int startYear = readStartYear(scanner, analysis);

		if (startYear == -1) {
			return;
		}

		int endYear = startYear + 10;

		long start = System.nanoTime();

		ArrayList<AircraftStatistics> results = analysis.getHighestAccidentAircraft(startYear, endYear);

		long end = System.nanoTime();

		System.out.println("\nSelected period: " + startYear + " - " + endYear);

		if (results.isEmpty()) {

			System.out.println("No matching aircraft statistics found.");

		} else {

			System.out.println("\nAircraft with highest accident count:");

			for (AircraftStatistics aircraft : results) {

				System.out.println(aircraft);
			}

			System.out.println("\nNumber of aircraft groups tied " + "for highest count: " + results.size());
		}

		printExecutionTime(start, end);
	}

	// ==========================================
	// FEATURE G
	// Sort aircraft statistics
	// ==========================================

	private static void featureG(Scanner scanner, OptimizedAnalysis analysis) {

		System.out.println("\n--- FEATURE G: AIRCRAFT SORTING ---");

		int startYear = readStartYear(scanner, analysis);

		if (startYear == -1) {
			return;
		}

		int endYear = startYear + 10;

		System.out.println("\nSorting options:");

		System.out.println("1. Accident count - descending");

		System.out.println("2. Fatality count - descending");

		System.out.println("3. Display both sorting results");

		int option = InputValidator.readRange(scanner, "Select sorting option: ", 1, 3);

		System.out.println("\nSelected period: " + startYear + " - " + endYear);

		// Sort by accident count
		if (option == 1 || option == 3) {

			long start = System.nanoTime();

			ArrayList<AircraftStatistics> results = analysis.sortAircraftStatistics(startYear, endYear, false);

			long end = System.nanoTime();

			System.out.println("\n--- SORTED BY ACCIDENT COUNT ---");

			printExecutionTime(start, end);

			displayAircraftStatistics(results);
		}

		// Sort by fatality count
		if (option == 2 || option == 3) {

			long start = System.nanoTime();

			ArrayList<AircraftStatistics> results = analysis.sortAircraftStatistics(startYear, endYear, true);

			long end = System.nanoTime();

			System.out.println("\n--- SORTED BY FATALITY COUNT ---");

			printExecutionTime(start, end);

			displayAircraftStatistics(results);
		}
	}

	// ==========================================
	// FEATURE H
	// Weather and flight phase analysis
	// ==========================================

	private static void featureH(Scanner scanner, OptimizedAnalysis analysis) {

		System.out.println("\n--- FEATURE H: WEATHER AND PHASE ANALYSIS ---");

		int startYear = readStartYear(scanner, analysis);

		if (startYear == -1) {
			return;
		}

		int endYear = startYear + 10;

		String weather = InputValidator.readText(scanner,
				"Enter weather condition " + "(e.g. VMC, IMC or blank for all): ");

		String phase = readPhase(scanner, analysis.getDistinctFlightPhases(), true);

		long start = System.nanoTime();

		ArrayList<WeatherStatistics> results = analysis.analyseWeatherAndPhase(startYear, endYear, weather, phase);

		long end = System.nanoTime();

		System.out.println("\nSelected period: " + startYear + " - " + endYear);

		System.out.println("Weather filter: " + displayFilter(weather));

		System.out.println("Flight phase filter: " + displayFilter(phase));

		if (results.isEmpty()) {

			System.out.println("No matching weather statistics found.");

		} else {

			System.out.println("\nWeather and flight phase statistics:");

			int rank = 1;

			for (WeatherStatistics item : results) {

				System.out.println(rank + ". " + item);

				rank++;
			}

			System.out.println("\nTotal weather-phase combinations: " + results.size());
		}

		printExecutionTime(start, end);
	}

	// ==========================================
	// ACCIDENT CATEGORY INPUT
	// ==========================================

	private static int readCategory(Scanner scanner) {

		System.out.println("\nAccident classification categories:");

		System.out.println("1. Everyone aboard died");

		System.out.println("2. Fatal accidents with survivors " + "greater than or equal to fatalities");

		System.out.println("3. Non-fatal accidents with serious " + "or minor injuries");

		System.out.println("4. Accidents with no fatalities " + "or injuries");

		return InputValidator.readRange(scanner, "Select accident category: ", 1, 4);
	}

	// ==========================================
	// CATEGORY NAME
	// ==========================================

	private static String getCategoryName(int category) {

		switch (category) {

		case 1:
			return "Everyone aboard died";

		case 2:
			return "Fatal accidents with survivors " + "greater than or equal to fatalities";

		case 3:
			return "Non-fatal accidents with injuries";

		case 4:
			return "No fatalities or injuries";

		default:
			return "Unknown category";
		}
	}

	// ==========================================
	// VALIDATE 10-YEAR PERIOD
	// ==========================================

	private static int readStartYear(Scanner scanner, OptimizedAnalysis analysis) {

		ArrayList<Integer> years = analysis.getDistinctYears();

		if (years.isEmpty()) {

			System.out.println("No valid years are available.");

			return -1;
		}

		int minimumYear = years.get(0);

		int maximumYear = years.get(years.size() - 1);

		if (maximumYear - minimumYear < 10) {

			System.out.println("Dataset does not contain a " + "sufficient year range.");

			return -1;
		}

		System.out.println("\nDataset year range: " + minimumYear + " - " + maximumYear);

		System.out.println("Available years: " + years);

		System.out.println("The selected period includes " + "both boundary years.");

		while (true) {

			int startYear = InputValidator.readRange(scanner, "Enter starting year: ", minimumYear, maximumYear - 10);

			int endYear = startYear + 10;

			boolean containsData = false;

			for (int year : years) {

				if (year >= startYear && year <= endYear) {

					containsData = true;
					break;
				}
			}

			if (containsData) {

				return startYear;
			}

			System.out.println("No data exists within that period. " + "Please select another year.");
		}
	}

	// ==========================================
	// FLIGHT PHASE INPUT VALIDATION
	// ==========================================

	private static String readPhase(Scanner scanner, ArrayList<String> phases, boolean optional) {

		System.out.println("\nAvailable flight phases:");

		for (String phase : phases) {

			System.out.println("- " + phase);
		}

		while (true) {

			String prompt = optional ? "Enter flight phase (blank for all): " : "Enter flight phase: ";

			String phase = InputValidator.readText(scanner, prompt).trim().toUpperCase(Locale.ROOT);

			if (optional && phase.isEmpty()) {

				return "";
			}

			if (phases.contains(phase)) {

				return phase;
			}

			System.out.println("Invalid flight phase. " + "Please select an available phase.");
		}
	}

	// ==========================================
	// DISPLAY FILTER
	// ==========================================

	private static String displayFilter(String value) {

		if (value == null || value.isBlank()) {

			return "ALL";
		}

		return value.trim().toUpperCase(Locale.ROOT);
	}

	// ==========================================
	// OPTIONAL ACCIDENT REPORT LISTING
	// ==========================================

	private static void offerReportListing(Scanner scanner, ArrayList<AccidentRecord> results) {

		System.out.println("\nMatching accidents: " + results.size());

		if (results.isEmpty()) {

			System.out.println("No matching accidents found.");

			return;
		}

		boolean showReports = InputValidator.readYesNo(scanner, "Display complete reports? (Y/N): ");

		if (showReports) {

			displayReports(results);
		}
	}

	// ==========================================
	// DISPLAY AIRCRAFT STATISTICS
	// ==========================================

	private static void displayAircraftStatistics(ArrayList<AircraftStatistics> results) {

		if (results.isEmpty()) {

			System.out.println("No aircraft statistics found.");

			return;
		}

		int rank = 1;

		for (AircraftStatistics aircraft : results) {

			System.out.println(rank + ". " + aircraft);

			rank++;
		}

		System.out.println("\nTotal aircraft groups: " + results.size());
	}

	// ==========================================
	// DISPLAY COMPLETE ACCIDENT REPORTS
	// ==========================================

	private static void displayReports(ArrayList<AccidentRecord> results) {

		if (results.isEmpty()) {

			System.out.println("No matching reports found.");

			return;
		}

		int reportNumber = 1;

		for (AccidentRecord record : results) {

			System.out.println("\n==========================================");

			System.out.println("REPORT NUMBER: " + reportNumber);

			System.out.println("==========================================");

			System.out.println("Event ID: " + record.getEventId());

			System.out.println("Investigation Type: " + record.getInvestigationType());

			System.out.println("Accident Number: " + record.getAccidentNumber());

			System.out.println("Event Date: " + record.getEventDate());

			System.out.println("Location: " + record.getLocation());

			System.out.println("Country: " + record.getCountry());

			System.out.println("Latitude: " + record.getLatitude());

			System.out.println("Longitude: " + record.getLongitude());

			System.out.println("Airport Code: " + record.getAirportCode());

			System.out.println("Airport Name: " + record.getAirportName());

			System.out.println("Injury Severity: " + record.getInjurySeverity());

			System.out.println("Aircraft Damage: " + record.getAircraftDamage());

			System.out.println("Aircraft Category: " + record.getAircraftCategory());

			System.out.println("Registration Number: " + record.getRegistrationNumber());

			System.out.println("Aircraft Make: " + record.getMake());

			System.out.println("Aircraft Model: " + record.getModel());

			System.out.println("Amateur Built: " + record.getAmateurBuilt());

			System.out.println("Number of Engines: " + record.getNumberOfEngines());

			System.out.println("Engine Type: " + record.getEngineType());

			System.out.println("FAR Description: " + record.getFarDescription());

			System.out.println("Schedule: " + record.getSchedule());

			System.out.println("Purpose of Flight: " + record.getPurposeOfFlight());

			System.out.println("Air Carrier: " + record.getAirCarrier());

			System.out.println("Total Fatal Injuries: " + record.getTotalFatalInjuries());

			System.out.println("Total Serious Injuries: " + record.getTotalSeriousInjuries());

			System.out.println("Total Minor Injuries: " + record.getTotalMinorInjuries());

			System.out.println("Total Uninjured: " + record.getTotalUninjured());

			System.out.println("Weather Condition: " + record.getWeatherCondition());

			System.out.println("Broad Phase of Flight: " + record.getBroadPhaseOfFlight());

			System.out.println("Report Status: " + record.getReportStatus());

			System.out.println("Publication Date: " + record.getPublicationDate());

			reportNumber++;
		}

		System.out.println("\nTotal reports displayed: " + results.size());
	}

	// ==========================================
	// EXECUTION TIME MEASUREMENT
	// ==========================================

	private static void printExecutionTime(long start, long end) {

		double executionTime = (end - start) / 1_000_000.0;

		System.out.printf("Optimized execution time: %.6f ms%n", executionTime);
	}
}
