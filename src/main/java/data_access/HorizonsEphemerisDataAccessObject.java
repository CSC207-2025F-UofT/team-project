package data_access;

import api.HorizonsCallBoundary;
import entity.EphemerisData;
import entity.ObserverLocation;
import use_case.get_ephemeris.CelestialPositionDataAccessInterface;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeFormatterBuilder;
import java.time.temporal.ChronoField;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class HorizonsEphemerisDataAccessObject implements CelestialPositionDataAccessInterface {

    private static final DateTimeFormatter INPUT_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")
            .withZone(ZoneOffset.UTC);

        private static final DateTimeFormatter RESPONSE_FORMAT = new DateTimeFormatterBuilder()
            .appendPattern("uuuu-MMM-dd HH:mm")
            .optionalStart()
            .appendPattern(":ss")
            .optionalStart()
            .appendFraction(ChronoField.NANO_OF_SECOND, 1, 9, true)
            .optionalEnd()
            .optionalEnd()
            .toFormatter(Locale.ENGLISH);

    private final HorizonsCallBoundary horizonsCall;

    public HorizonsEphemerisDataAccessObject(
            HorizonsCallBoundary horizonsCall) {
        this.horizonsCall = horizonsCall;
    }

    @Override
    public List<EphemerisData> getEphemeris(
            String objectName,
            ObserverLocation location,
            Instant startTime,
            Instant endTime) {

        String rawData = horizonsCall.getEphemerisData(
                objectName,
                INPUT_FORMAT.format(startTime),
                INPUT_FORMAT.format(endTime),
                String.valueOf(location.getLongitude()),
                String.valueOf(location.getLatitude())
        );

        return parseEphemeris(rawData, objectName, location);
    }

    /**
     * Converts NASA Horizons CSV observations into EphemerisData.
     * @param rawData the raw Horizons API response
     * @param objectName the Horizons object identifier
     * @param location the observer's location
     * @return the parsed ephemeris observations
     */
    private List<EphemerisData> parseEphemeris(
            String rawData,
            String objectName,
            ObserverLocation location) {

        List<EphemerisData> results = new ArrayList<>();

        int start = rawData.indexOf("$$SOE");
        int end = rawData.indexOf("$$EOE");

        if (start == -1 || end <= start) {
            throw new IllegalArgumentException("Invalid ephemeris response.");
        }

        String table = rawData.substring(start + 5, end);
        String[] lines = table.split("\\R");

        for (String line : lines) {
            if (line.isBlank()) {
                continue;
            }

            String[] columns = line.split(",", -1);

            if (columns.length < 5) {
                throw new IllegalArgumentException("Invalid ephemeris observation: " + line);
            }

            String date = columns[0].trim();

            LocalDateTime dateTime = LocalDateTime.parse(date, RESPONSE_FORMAT);

            int timestamp = Math.toIntExact(dateTime.toEpochSecond(ZoneOffset.UTC));

            float azimuth = Float.parseFloat(columns[3].trim());

            float altitude = Float.parseFloat(columns[4].trim());

            EphemerisData observation = new EphemerisData(
                    objectName,
                    timestamp,
                    (float) location.getLongitude(),
                    (float) location.getLatitude(),
                    azimuth,
                    altitude
            );

            results.add(observation);
        }

        return results;
    }
}
