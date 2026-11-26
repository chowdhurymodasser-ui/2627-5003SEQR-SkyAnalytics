
package parser;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.charset.StandardCharsets;
import java.io.IOException;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;

import java.util.ArrayList;

import com.opencsv.CSVReader;
import com.opencsv.exceptions.CsvValidationException;

import model.AccidentRecord;

public class CSVLoader {

    private static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern("MM/dd/uuuu")
            .withResolverStyle(ResolverStyle.STRICT);

    // Expected CSV column names
    private static final String[] EXPECTED_HEADERS = {
        "EventId", "InvestigationType", "AccidentNumber",
        "EventDate", "Location", "Country", "Latitude",
        "Longitude", "AirportCode", "AirportName",
        "InjurySeverity", "AircraftDamage", "AircraftCategory",
        "RegistrationNumber", "Make", "Model", "AmateurBuilt",
        "NumberOfEngines", "EngineType", "FARDescription",
        "Schedule", "PurposeOfFlight", "AirCarrier",
        "TotalFatalInjuries", "TotalSeriousInjuries",
        "TotalMinorInjuries", "TotalUninjured",
        "WeatherCondition", "BroadPhaseOfFlight",
        "ReportStatus", "PublicationDate"
    };

    // Load CSV records into an ArrayList
    public ArrayList<AccidentRecord> loadData(String filePath)
            throws IOException, CsvValidationException {

        ArrayList<AccidentRecord> records = new ArrayList<>();

        int totalRows = 0;
        int skippedRows = 0;

        try (CSVReader reader = new CSVReader(
                Files.newBufferedReader(
                    Path.of(filePath),
                    StandardCharsets.UTF_8))) {

            String[] header = reader.readNext();

            if (header == null) {
                throw new IOException("CSV file is empty.");
            }

            // Remove BOM character from the first header
            header[0] = header[0].replace("\uFEFF", "");

            // Validate column count
            if (header.length != EXPECTED_HEADERS.length) {
                throw new IOException("Invalid CSV column count.");
            }

            // Validate column names and order
            for (int i = 0; i < header.length; i++) {

                if (!EXPECTED_HEADERS[i].equals(header[i].trim())) {
                    throw new IOException(
                        "Unexpected column at index " + i
                        + ": " + header[i]);
                }
            }

            String[] row;

            while ((row = reader.readNext()) != null) {

                totalRows++;

                // Skip rows with incorrect column counts
                if (row.length != EXPECTED_HEADERS.length) {
                    skippedRows++;
                    continue;
                }

                // Skip rows without an event identifier
                if (cleanString(row[0]).isEmpty()) {
                    skippedRows++;
                    continue;
                }

                AccidentRecord record = new AccidentRecord(

                    cleanString(row[0]),
                    cleanString(row[1]),
                    cleanString(row[2]),
                    parseDate(row[3]),
                    cleanString(row[4]),
                    cleanString(row[5]),
                    cleanString(row[6]),
                    cleanString(row[7]),
                    cleanString(row[8]),
                    cleanString(row[9]),
                    cleanString(row[10]),
                    cleanString(row[11]),
                    cleanString(row[12]),
                    cleanString(row[13]),
                    cleanString(row[14]),
                    cleanString(row[15]),
                    cleanString(row[16]),
                    parseInteger(row[17]),
                    cleanString(row[18]),
                    cleanString(row[19]),
                    cleanString(row[20]),
                    cleanString(row[21]),
                    cleanString(row[22]),
                    parseInteger(row[23]),
                    parseInteger(row[24]),
                    parseInteger(row[25]),
                    parseInteger(row[26]),
                    cleanString(row[27]),
                    cleanString(row[28]),
                    cleanString(row[29]),
                    parseDate(row[30])
                );

                records.add(record);
            }
        }

        System.out.println("\nDataset Loading Summary");
        System.out.println("-----------------------------");
        System.out.println("Total rows read: " + totalRows);
        System.out.println("Records loaded: " + records.size());
        System.out.println("Rows skipped: " + skippedRows);

        return records;
    }

    // Remove unnecessary whitespace
    private String cleanString(String value) {

        if (value == null) {
            return "";
        }

        return value.trim();
    }

    // Convert text into a LocalDate
    private LocalDate parseDate(String value) {

        if (value == null || value.isBlank()) {
            return null;
        }

        try {

            return LocalDate.parse(value.trim(), DATE_FORMAT);

        } catch (DateTimeParseException e) {

            return null;
        }
    }

    // Convert text into a non-negative Integer
    private Integer parseInteger(String value) {

        if (value == null || value.isBlank()) {
            return null;
        }

        try {

            int number = Integer.parseInt(value.trim());

            if (number < 0) {
                return null;
            }

            return number;

        } catch (NumberFormatException e) {

            return null;
        }
    }
}
