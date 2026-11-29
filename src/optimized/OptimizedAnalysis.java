
package optimized;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Locale;
import java.util.TreeMap;
import java.util.TreeSet;

import model.AccidentRecord;
import model.AircraftStatistics;
import model.WeatherStatistics;

public class OptimizedAnalysis {

	// Sorted collections for Features A and B
	private final TreeSet<Integer> distinctYears;
	private final TreeSet<String> distinctFlightPhases;

	// Year and flight phase index for Feature C
	private final HashMap<Integer, HashMap<String, ArrayList<AccidentRecord>>> yearPhaseIndex;

	// Classification index for Feature D
	private final HashMap<Integer, ArrayList<AccidentRecord>> classificationIndex;

	// Year-based accident index for Features F, G and H
	private final TreeMap<Integer, ArrayList<AccidentRecord>> accidentYearIndex;

	// Classification and year index for Feature E
	private final HashMap<Integer, TreeMap<Integer, ArrayList<AccidentRecord>>> classificationYearIndex;

	// Composite keys for efficient grouping
	private record AircraftKey(String make, String model) {
	}

	private record WeatherKey(String weather, String phase) {
	}

	// ==========================================
	// CONSTRUCTOR
	// ==========================================

	public OptimizedAnalysis(ArrayList<AccidentRecord> records) {

		distinctYears = new TreeSet<>();
		distinctFlightPhases = new TreeSet<>();

		yearPhaseIndex = new HashMap<>();
		classificationIndex = new HashMap<>();
		accidentYearIndex = new TreeMap<>();
		classificationYearIndex = new HashMap<>();

		buildIndexes(records);
	}

	// ==========================================
	// HELPER METHODS
	// ==========================================

	private String normalize(String value) {

		return value == null ? "" : value.trim().toUpperCase(Locale.ROOT);
	}

	private boolean isAccident(AccidentRecord record) {

		return normalize(record.getInvestigationType()).equals("ACCIDENT");
	}

	private boolean matchesFilter(String actual, String requested) {

		String filter = normalize(requested);

		return filter.isEmpty() || normalize(actual).equals(filter);
	}

	// ==========================================
	// ACCIDENT CLASSIFICATION
	// ==========================================

	private boolean matchesClassification(AccidentRecord record, int category) {

		Integer fatal = record.getTotalFatalInjuries();
		Integer serious = record.getTotalSeriousInjuries();
		Integer minor = record.getTotalMinorInjuries();
		Integer uninjured = record.getTotalUninjured();

		switch (category) {

		// Category 1: Everyone aboard died
		case 1:

			return fatal != null && fatal > 0 && serious != null && serious == 0 && minor != null && minor == 0
					&& uninjured != null && uninjured == 0;

		// Category 2: Fatal accident with
		// survivors greater than or equal to fatalities
		case 2:

			if (fatal == null || fatal == 0) {
				return false;
			}

			long knownSurvivors = (serious == null ? 0L : serious) + (minor == null ? 0L : minor)
					+ (uninjured == null ? 0L : uninjured);

			return knownSurvivors >= fatal;

		// Category 3: Non-fatal accident with injuries
		case 3:

			return fatal != null && fatal == 0 && ((serious != null && serious > 0) || (minor != null && minor > 0));

		// Category 4: No fatalities or injuries
		case 4:

			return fatal != null && fatal == 0 && serious != null && serious == 0 && minor != null && minor == 0;

		default:

			return false;
		}
	}

	// ==========================================
	// BUILD OPTIMIZED INDEXES
	// ==========================================

	private void buildIndexes(ArrayList<AccidentRecord> records) {

		for (AccidentRecord record : records) {

			String phase = normalize(record.getBroadPhaseOfFlight());

			Integer year = null;

			// Store distinct flight phases
			if (!phase.isEmpty()) {

				distinctFlightPhases.add(phase);
			}

			// Store distinct years and year-phase index
			if (record.getEventDate() != null) {

				year = record.getEventDate().getYear();

				distinctYears.add(year);

				yearPhaseIndex.computeIfAbsent(year, _ -> new HashMap<>())
						.computeIfAbsent(phase, _ -> new ArrayList<>()).add(record);
			}

			// Remaining indexes contain accidents only
			if (!isAccident(record)) {
				continue;
			}

			// Store accidents by year
			if (year != null) {

				accidentYearIndex.computeIfAbsent(year, _ -> new ArrayList<>()).add(record);
			}

			// Preclassify accidents
			for (int category = 1; category <= 4; category++) {

				if (matchesClassification(record, category)) {

					classificationIndex.computeIfAbsent(category, _ -> new ArrayList<>()).add(record);

					// Store classified accidents by year
					if (year != null) {

						classificationYearIndex.computeIfAbsent(category, _ -> new TreeMap<>())
								.computeIfAbsent(year, _ -> new ArrayList<>()).add(record);
					}
				}
			}
		}
	}

	// ==========================================
	// FEATURE A
	// List all distinct years
	// ==========================================

	public ArrayList<Integer> getDistinctYears() {

		return new ArrayList<>(distinctYears);
	}

	// ==========================================
	// FEATURE B
	// List all distinct flight phases
	// ==========================================

	public ArrayList<String> getDistinctFlightPhases() {

		return new ArrayList<>(distinctFlightPhases);
	}

	// ==========================================
	// FEATURE C
	// Filter reports by year and flight phase
	// ==========================================

	public ArrayList<AccidentRecord> filterByYearAndPhase(int year, String phase) {

		HashMap<String, ArrayList<AccidentRecord>> phaseMap = yearPhaseIndex.get(year);

		if (phaseMap == null) {

			return new ArrayList<>();
		}

		ArrayList<AccidentRecord> results = phaseMap.get(normalize(phase));

		if (results == null) {

			return new ArrayList<>();
		}

		return new ArrayList<>(results);
	}

	// ==========================================
	// FEATURE D
	// Retrieve accidents by classification
	// ==========================================

	public ArrayList<AccidentRecord> classifyAccidents(int category) {

		ArrayList<AccidentRecord> results = classificationIndex.get(category);

		if (results == null) {

			return new ArrayList<>();
		}

		return new ArrayList<>(results);
	}

	// ==========================================
	// FEATURE E
	// Filter classified accidents by period,
	// flight phase, aircraft make and model
	// ==========================================

	public ArrayList<AccidentRecord> filterAccidents(int category, int startYear, int endYear, String phase,
			String make, String model) {

		ArrayList<AccidentRecord> results = new ArrayList<>();

		// Validate year range
		if (startYear > endYear) {

			return results;
		}

		TreeMap<Integer, ArrayList<AccidentRecord>> yearMap = classificationYearIndex.get(category);

		if (yearMap == null) {

			return results;
		}

		// Search only the selected category and years
		for (ArrayList<AccidentRecord> yearRecords : yearMap.subMap(startYear, true, endYear, true).values()) {

			for (AccidentRecord record : yearRecords) {

				// Filter by flight phase
				if (!matchesFilter(record.getBroadPhaseOfFlight(), phase)) {
					continue;
				}

				// Filter by aircraft make
				if (!matchesFilter(record.getMake(), make)) {
					continue;
				}

				// Filter by aircraft model
				if (!matchesFilter(record.getModel(), model)) {
					continue;
				}

				results.add(record);
			}
		}

		return results;
	}

	// ==========================================
	// AIRCRAFT STATISTICS HELPER
	// Used by Features F and G
	// ==========================================

	public ArrayList<AircraftStatistics> getAircraftStatistics(int startYear, int endYear) {

		HashMap<AircraftKey, AircraftStatistics> statisticsMap = new HashMap<>();

		if (startYear > endYear) {

			return new ArrayList<>();
		}

		// Access accidents within the selected period
		for (ArrayList<AccidentRecord> yearRecords : accidentYearIndex.subMap(startYear, true, endYear, true)
				.values()) {

			for (AccidentRecord record : yearRecords) {

				String make = normalize(record.getMake());

				String model = normalize(record.getModel());

				// Ignore records without make or model
				if (make.isEmpty() || model.isEmpty()) {

					continue;
				}

				// Create a composite aircraft key
				AircraftKey key = new AircraftKey(make, model);

				// Retrieve or create aircraft statistics
				AircraftStatistics statistics = statisticsMap.computeIfAbsent(key,
						item -> new AircraftStatistics(item.make(), item.model()));

				// Update accident and fatality counts
				statistics.addAccident(record.getTotalFatalInjuries());
			}
		}

		return new ArrayList<>(statisticsMap.values());
	}

	// ==========================================
	// FEATURE F
	// Aircraft with highest accident count
	// ==========================================

	public ArrayList<AircraftStatistics> getHighestAccidentAircraft(int startYear, int endYear) {

		ArrayList<AircraftStatistics> statistics = getAircraftStatistics(startYear, endYear);

		ArrayList<AircraftStatistics> highest = new ArrayList<>();

		int maximum = 0;

		for (AircraftStatistics aircraft : statistics) {

			int accidentCount = aircraft.getAccidentCount();

			if (accidentCount > maximum) {

				maximum = accidentCount;

				highest.clear();

				highest.add(aircraft);

			} else if (accidentCount == maximum) {

				highest.add(aircraft);
			}
		}

		// Alphabetical ordering for tied results
		highest.sort(Comparator.comparing(AircraftStatistics::getMake).thenComparing(AircraftStatistics::getModel));

		return highest;
	}

	// ==========================================
	// FEATURE G
	// Sort aircraft by accident count or fatalities
	// ==========================================

	public ArrayList<AircraftStatistics> sortAircraftStatistics(int startYear, int endYear, boolean sortByFatalities) {

		ArrayList<AircraftStatistics> statistics = getAircraftStatistics(startYear, endYear);

		Comparator<AircraftStatistics> comparator;

		// Sort by fatality count
		if (sortByFatalities) {

			comparator = Comparator.comparingLong(AircraftStatistics::getFatalityCount).reversed();

		} else {

			// Sort by accident count
			comparator = Comparator.comparingInt(AircraftStatistics::getAccidentCount).reversed();
		}

		// Alphabetical tie-breaking
		comparator = comparator.thenComparing(AircraftStatistics::getMake).thenComparing(AircraftStatistics::getModel);

		// Efficient Java library sorting
		statistics.sort(comparator);

		return statistics;
	}

	// ==========================================
	// FEATURE H
	// Weather and flight phase analysis
	// ==========================================

	public ArrayList<WeatherStatistics> analyseWeatherAndPhase(int startYear, int endYear, String weatherFilter,
			String phaseFilter) {

		HashMap<WeatherKey, WeatherStatistics> statisticsMap = new HashMap<>();

		if (startYear > endYear) {

			return new ArrayList<>();
		}

		// Search only accidents in the selected years
		for (ArrayList<AccidentRecord> yearRecords : accidentYearIndex.subMap(startYear, true, endYear, true)
				.values()) {

			for (AccidentRecord record : yearRecords) {

				String weather = normalize(record.getWeatherCondition());

				String phase = normalize(record.getBroadPhaseOfFlight());

				// Ignore missing weather or phase values
				if (weather.isEmpty() || phase.isEmpty()) {

					continue;
				}

				// Apply weather filter
				if (!matchesFilter(weather, weatherFilter)) {

					continue;
				}

				// Apply flight phase filter
				if (!matchesFilter(phase, phaseFilter)) {

					continue;
				}

				// Create a composite weather-phase key
				WeatherKey key = new WeatherKey(weather, phase);

				// Retrieve or create weather statistics
				WeatherStatistics statistics = statisticsMap.computeIfAbsent(key,
						item -> new WeatherStatistics(item.weather(), item.phase()));

				// Update accident and fatality counts
				statistics.addAccident(record.getTotalFatalInjuries());
			}
		}

		ArrayList<WeatherStatistics> results = new ArrayList<>(statisticsMap.values());

		// Sort by accident count in descending order
		results.sort(Comparator.comparingInt(WeatherStatistics::getAccidentCount).reversed()
				.thenComparing(WeatherStatistics::getWeather).thenComparing(WeatherStatistics::getPhase));

		return results;
	}
}
