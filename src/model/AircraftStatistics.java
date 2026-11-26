
package model;

public class AircraftStatistics {

    private final String make;
    private final String model;

    private int accidentCount;
    private long fatalityCount;
    private int unknownFatalityRecords;

    public AircraftStatistics(String make, String model) {
        this.make = make;
        this.model = model;
        this.accidentCount = 0;
        this.fatalityCount = 0;
        this.unknownFatalityRecords = 0;
    }

    public void addAccident(Integer fatalities) {

        accidentCount++;

        if (fatalities != null) {
            fatalityCount += fatalities;
        } else {
            unknownFatalityRecords++;
        }
    }

    public String getMake() {
        return make;
    }

    public String getModel() {
        return model;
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

        return make + " " + model
                + " | Accidents: " + accidentCount
                + " | Known fatalities: " + fatalityCount
                + " | Unknown fatality records: "
                + unknownFatalityRecords;
    }
}
