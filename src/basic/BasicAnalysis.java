
package basic;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Locale;

import model.AccidentRecord;
import model.AircraftStatistics;
import model.WeatherStatistics;

public class BasicAnalysis {

    private final ArrayList<AccidentRecord> records;

    public BasicAnalysis(ArrayList<AccidentRecord> records) {
        this.records = records;
    }

    // Normalize text for consistent comparisons
    private String normalize(String value) {

        if (value == null) {
            return "";
        }

        return value.trim().toUpperCase(Locale.ROOT);
    }

    // Check whether a report represents an accident
    private boolean isAccident(AccidentRecord record) {

        return normalize(record.getInvestigationType())
                .equals("ACCIDENT");
    }

    // Check inclusive year range
    private boolean isWithinPeriod(
            AccidentRecord record,
            int startYear,
            int endYear) {

        if (record.getEventDate() == null) {
            return false;
        }

        int year = record.getEventDate().getYear();

        return year >= startYear && year <= endYear;
    }

    // Check optional text filters
    private boolean matchesFilter(
            String actual, String requested) {

        String filter = normalize(requested);

        return filter.isEmpty()
                || normalize(actual).equals(filter);
    }

    // ==========================================
    // FEATURE A: DISTINCT EVENT YEARS
    // ==========================================

    public ArrayList<Integer> getDistinctYears() {

        ArrayList<Integer> years = new ArrayList<>();

        for (AccidentRecord record : records) {

            if (record.getEventDate() == null) {
                continue;
            }

            int year = record.getEventDate().getYear();

            if (!years.contains(year)) {
                years.add(year);
            }
        }

        Collections.sort(years);

        return years;
    }

    // ==========================================
    // FEATURE B: DISTINCT FLIGHT PHASES
    // ==========================================

    public ArrayList<String> getDistinctFlightPhases() {

        ArrayList<String> phases = new ArrayList<>();

        for (AccidentRecord record : records) {

            String phase =
                    normalize(record.getBroadPhaseOfFlight());

            if (!phase.isEmpty() && !phases.contains(phase)) {
                phases.add(phase);
            }
        }

        Collections.sort(phases);

        return phases;
    }

    // ==========================================
    // FEATURE C: FILTER BY YEAR AND PHASE
    // ==========================================

    public ArrayList<AccidentRecord> filterByYearAndPhase(
            int year, String phase) {

        ArrayList<AccidentRecord> results =
                new ArrayList<>();

        for (AccidentRecord record : records) {

            if (record.getEventDate() == null) {
                continue;
            }

            if (record.getEventDate().getYear() == year
                    && normalize(record.getBroadPhaseOfFlight())
                    .equals(normalize(phase))) {

                results.add(record);
            }
        }

        return results;
    }

    // ==========================================
    // FEATURE D: INJURY CLASSIFICATIONS
    // ==========================================

    private boolean matchesClassification(
            AccidentRecord record, int category) {

        Integer fatal = record.getTotalFatalInjuries();
        Integer serious = record.getTotalSeriousInjuries();
        Integer minor = record.getTotalMinorInjuries();
        Integer uninjured = record.getTotalUninjured();

        switch (category) {

            case 1:
                // Everyone aboard died
                return fatal != null && fatal > 0
                        && serious != null && serious == 0
                        && minor != null && minor == 0
                        && uninjured != null && uninjured == 0;

            case 2:
                // Fatal accident with survivors >= fatalities
                if (fatal == null || fatal == 0) {
                    return false;
                }

                long knownSurvivors =
                        (serious == null ? 0L : serious)
                        + (minor == null ? 0L : minor)
                        + (uninjured == null ? 0L : uninjured);

                return knownSurvivors >= fatal;

            case 3:
                // Nonfatal accident with injuries
                return fatal != null && fatal == 0
                        && ((serious != null && serious > 0)
                        || (minor != null && minor > 0));

            case 4:
                // No fatalities or injuries
                return fatal != null && fatal == 0
                        && serious != null && serious == 0
                        && minor != null && minor == 0;

            default:
                return false;
        }
    }

    public ArrayList<AccidentRecord> classifyAccidents(
            int category) {

        ArrayList<AccidentRecord> results =
                new ArrayList<>();

        for (AccidentRecord record : records) {

            if (isAccident(record)
                    && matchesClassification(record, category)) {

                results.add(record);
            }
        }

        return results;
    }

    // ==========================================
    // FEATURE E: ADVANCED FILTERING
    // ==========================================

    public ArrayList<AccidentRecord> filterAccidents(
            int category,
            int startYear,
            int endYear,
            String phase,
            String make,
            String model) {

        ArrayList<AccidentRecord> results =
                new ArrayList<>();

        for (AccidentRecord record : records) {

            if (!isAccident(record)) {
                continue;
            }

            if (!matchesClassification(record, category)) {
                continue;
            }

            if (!isWithinPeriod(record, startYear, endYear)) {
                continue;
            }

            if (!matchesFilter(
                    record.getBroadPhaseOfFlight(), phase)) {
                continue;
            }

            if (!matchesFilter(record.getMake(), make)) {
                continue;
            }

            if (!matchesFilter(record.getModel(), model)) {
                continue;
            }

            results.add(record);
        }

        return results;
    }

    // ==========================================
    // AIRCRAFT GROUPING FOR FEATURES F AND G
    // ==========================================

    public ArrayList<AircraftStatistics> getAircraftStatistics(
            int startYear, int endYear) {

        ArrayList<AircraftStatistics> statistics =
                new ArrayList<>();

        for (AccidentRecord record : records) {

            if (!isAccident(record)
                    || !isWithinPeriod(
                            record, startYear, endYear)) {
                continue;
            }

            String make = normalize(record.getMake());
            String model = normalize(record.getModel());

            if (make.isEmpty() || model.isEmpty()) {
                continue;
            }

            AircraftStatistics existing = null;

            // Exhaustive linear search
            for (AircraftStatistics aircraft : statistics) {

                if (aircraft.getMake().equals(make)
                        && aircraft.getModel().equals(model)) {

                    existing = aircraft;
                    break;
                }
            }

            if (existing == null) {

                existing = new AircraftStatistics(make, model);

                statistics.add(existing);
            }

            existing.addAccident(
                    record.getTotalFatalInjuries());
        }

        return statistics;
    }

    // ==========================================
    // FEATURE F: HIGHEST ACCIDENT COUNT
    // ==========================================

    public ArrayList<AircraftStatistics>
            getHighestAccidentAircraft(
                    int startYear, int endYear) {

        ArrayList<AircraftStatistics> statistics =
                getAircraftStatistics(startYear, endYear);

        ArrayList<AircraftStatistics> highest =
                new ArrayList<>();

        int maximum = 0;

        for (AircraftStatistics aircraft : statistics) {

            if (aircraft.getAccidentCount() > maximum) {

                maximum = aircraft.getAccidentCount();

                highest.clear();
                highest.add(aircraft);

            } else if (aircraft.getAccidentCount() == maximum) {

                highest.add(aircraft);
            }
        }

        return highest;
    }

    // ==========================================
    // FEATURE G: SORT AIRCRAFT STATISTICS
    // ==========================================

    public ArrayList<AircraftStatistics> sortAircraftStatistics(
            int startYear,
            int endYear,
            boolean sortByFatalities) {

        ArrayList<AircraftStatistics> statistics =
                getAircraftStatistics(startYear, endYear);

        // Selection sort in descending order
        for (int i = 0; i < statistics.size() - 1; i++) {

            int maximumIndex = i;

            for (int j = i + 1; j < statistics.size(); j++) {

                long currentValue;
                long maximumValue;

                if (sortByFatalities) {

                    currentValue =
                            statistics.get(j).getFatalityCount();

                    maximumValue =
                            statistics.get(maximumIndex)
                            .getFatalityCount();

                } else {

                    currentValue =
                            statistics.get(j).getAccidentCount();

                    maximumValue =
                            statistics.get(maximumIndex)
                            .getAccidentCount();
                }

                if (currentValue > maximumValue) {
                    maximumIndex = j;
                }
            }

            if (maximumIndex != i) {

                Collections.swap(
                        statistics, i, maximumIndex);
            }
        }

        return statistics;
    }

    // ==========================================
    // FEATURE H: WEATHER AND FLIGHT PHASE
    // ==========================================

    public ArrayList<WeatherStatistics> analyseWeatherAndPhase(
            int startYear,
            int endYear,
            String weatherFilter,
            String phaseFilter) {

        ArrayList<WeatherStatistics> statistics =
                new ArrayList<>();

        for (AccidentRecord record : records) {

            if (!isAccident(record)
                    || !isWithinPeriod(
                            record, startYear, endYear)) {
                continue;
            }

            String weather =
                    normalize(record.getWeatherCondition());

            String phase =
                    normalize(record.getBroadPhaseOfFlight());

            if (weather.isEmpty() || phase.isEmpty()) {
                continue;
            }

            if (!matchesFilter(weather, weatherFilter)
                    || !matchesFilter(phase, phaseFilter)) {
                continue;
            }

            WeatherStatistics existing = null;

            for (WeatherStatistics item : statistics) {

                if (item.getWeather().equals(weather)
                        && item.getPhase().equals(phase)) {

                    existing = item;
                    break;
                }
            }

            if (existing == null) {

                existing = new WeatherStatistics(
                        weather, phase);

                statistics.add(existing);
            }

            existing.addAccident(
                    record.getTotalFatalInjuries());
        }

        // Selection sort by accident count
        for (int i = 0; i < statistics.size() - 1; i++) {

            int maximumIndex = i;

            for (int j = i + 1; j < statistics.size(); j++) {

                if (statistics.get(j).getAccidentCount()
                        > statistics.get(maximumIndex)
                        .getAccidentCount()) {

                    maximumIndex = j;
                }
            }

            Collections.swap(statistics, i, maximumIndex);
        }

        return statistics;
    }
}
