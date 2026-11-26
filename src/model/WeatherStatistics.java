
package model;

public class WeatherStatistics {

    private final String weather;
    private final String phase;

    private int accidentCount;
    private long fatalityCount;
    private int unknownFatalityRecords;

    public WeatherStatistics(String weather, String phase) {

        this.weather = weather;
        this.phase = phase;
    }

    public void addAccident(Integer fatalities) {

        accidentCount++;

        if (fatalities != null) {
            fatalityCount += fatalities;
        } else {
            unknownFatalityRecords++;
        }
    }

    public String getWeather() {
        return weather;
    }

    public String getPhase() {
        return phase;
    }

    public int getAccidentCount() {
        return accidentCount;
    }

    public long getFatalityCount() {
        return fatalityCount;
    }

    public int getUnknownFatalityRecords() {
        return unknownFatalityRecords;
    }

    @Override
    public String toString() {

        return weather + " | " + phase
                + " | Accidents: " + accidentCount
                + " | Known fatalities: " + fatalityCount
                + " | Unknown fatality records: "
                + unknownFatalityRecords;
    }
}
