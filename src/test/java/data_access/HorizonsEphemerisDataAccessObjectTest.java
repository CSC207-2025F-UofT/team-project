package data_access;

import static org.junit.jupiter.api.Assertions.*;

import api.HorizonsCallBoundary;
import entity.EphemerisData;
import entity.ObserverLocation;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;

class HorizonsEphemerisDataAccessObjectTest {

    private static final String SAMPLE_RESPONSE =
            "NASA Horizons Response\n"
                    + "$$SOE\n"
                    + " 2026-Dec-03 00:00, , , 19.498663, -31.530095,\n"
                    + " 2026-Dec-03 11:00,A,m, 184.259628, 58.969445,\n"
                    + "$$EOE\n";

    private static final Instant START =
            Instant.parse("2026-12-03T00:00:00Z");
    private static final Instant END =
            Instant.parse("2026-12-04T00:00:00Z");

    @Test
    void successParsingTest() {
        FakeHorizonsCall fakeCall = new FakeHorizonsCall(SAMPLE_RESPONSE);

        HorizonsEphemerisDataAccessObject dao = new HorizonsEphemerisDataAccessObject(fakeCall);

        List<EphemerisData> results = dao.getEphemeris(
                "499",
                new ObserverLocation(43.6532, -79.3832),
                START,
                END
        );

        assertEquals(2, results.size());

        EphemerisData first = results.get(0);

        assertEquals("499", first.getName());
        assertEquals(START.getEpochSecond(), first.getTime());

        assertEquals(19.498663f, first.getObservedObjectLocation().get(0), 0.0001f);

        assertEquals(-31.530095f, first.getObservedObjectLocation().get(1), 0.0001f);

        EphemerisData second = results.get(1);

        assertEquals(184.259628f, second.getObservedObjectLocation().get(0), 0.0001f);

        assertEquals(58.969445f, second.getObservedObjectLocation().get(1), 0.0001f);
    }

        @Test
        void parsesSecondPrecisionTimestamps() {
                FakeHorizonsCall fakeCall = new FakeHorizonsCall(
                                "$$SOE\n 2026-Dec-03 00:00:30.0000, , , 19.498663, -31.530095,\n$$EOE");
                HorizonsEphemerisDataAccessObject dao = new HorizonsEphemerisDataAccessObject(fakeCall);

                List<EphemerisData> results = dao.getEphemeris(
                                "499", new ObserverLocation(43.6532, -79.3832), START, END);

                assertEquals(1, results.size());
                assertEquals(Instant.parse("2026-12-03T00:00:30Z").getEpochSecond(), results.get(0).getTime());
        }

    @Test
    void apiArgumentsTest() {
        FakeHorizonsCall fakeCall = new FakeHorizonsCall(SAMPLE_RESPONSE);

        HorizonsEphemerisDataAccessObject dao = new HorizonsEphemerisDataAccessObject(fakeCall);

        dao.getEphemeris(
                "499",
                new ObserverLocation(43.6532, -79.3832),
                START,
                END
        );

        assertEquals("499", fakeCall.command);
        assertEquals("2026-12-03 00:00:00", fakeCall.startTime);
        assertEquals("2026-12-04 00:00:00", fakeCall.endTime);
        assertEquals("-79.3832", fakeCall.longitude);
        assertEquals("43.6532", fakeCall.latitude);
    }

    @Test
    void failureMissingMarkersTest() {
        FakeHorizonsCall fakeCall = new FakeHorizonsCall("Invalid API response");

        HorizonsEphemerisDataAccessObject dao = new HorizonsEphemerisDataAccessObject(fakeCall);

        assertThrows(IllegalArgumentException.class,
                () -> dao.getEphemeris("499", new ObserverLocation(43.6532, -79.3832),
                        START,
                        END
                ));
    }

    @Test
    void failureMalformedObservationTest() {
        FakeHorizonsCall fakeCall = new FakeHorizonsCall(
                "$$SOE\nInvalid,row\n$$EOE");

        HorizonsEphemerisDataAccessObject dao =
                new HorizonsEphemerisDataAccessObject(fakeCall);

        assertThrows(IllegalArgumentException.class,
                () -> dao.getEphemeris(
                        "499",
                        new ObserverLocation(43.6532, -79.3832),
                        START,
                        END
                ));
    }

    /**
     * Fake Horizons client that returns predefined text.
     */
    private static class FakeHorizonsCall implements HorizonsCallBoundary {

        private final String response;
        private String command;
        private String startTime;
        private String endTime;
        private String longitude;
        private String latitude;

        FakeHorizonsCall(String response) {
            this.response = response;
        }

        @Override
        public String getBodySearch(String command) {
            return "";
        }

        @Override
        public String getEphemerisData(
                String command,
                String startTime,
                String endTime,
                String longitude,
                String latitude) {

            this.command = command;
            this.startTime = startTime;
            this.endTime = endTime;
            this.longitude = longitude;
            this.latitude = latitude;

            return response;
        }
    }
}
