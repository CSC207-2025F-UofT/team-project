package use_case.get_ephemeris;

import static org.junit.jupiter.api.Assertions.*;

import entity.EphemerisData;
import entity.ObserverLocation;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;

class GetEphemerisInteractorTest {

    private static final Instant START = Instant.parse("2026-12-03T00:00:00Z");
    private static final Instant END = Instant.parse("2026-12-04T00:00:00Z");

    @Test
    void successTest() {
        EphemerisData expected = new EphemerisData(
                "499", (int) START.getEpochSecond(),
                -79.3832f, 43.6532f,
                19.498663f, -31.530095f
        );

        FakeDataAccess dataAccess = new FakeDataAccess(List.of(expected));

        RecordingPresenter presenter = new RecordingPresenter();

        GetEphemerisInputData inputData = createInput("499", -79.3832, 43.6532, START, END);

        new GetEphemerisInteractor(dataAccess, presenter).execute(inputData);

        assertNotNull(presenter.successData);
        assertNull(presenter.errorMessage);
        assertEquals(1, dataAccess.callCount);
        assertEquals(1, presenter.successData.getEphemerisData().size());

        EphemerisData actual = presenter.successData.getEphemerisData().get(0);

        assertEquals("499", actual.getName());
        assertEquals(expected.getTime(), actual.getTime());
    }

    @Test
    void failureBlankObjectTest() {
        assertFailure(
                createInput("", -79.3832, 43.6532, START, END),
                "Invalid celestial object."
        );
    }

    @Test
    void failureInvalidLocationTest() {
        assertFailure(
                createInput("499", -79.3832, 95.0, START, END),
                "Invalid observer location."
        );
    }

    @Test
    void failureInvalidTimeRangeTest() {
        assertFailure(
                createInput("499", -79.3832, 43.6532, END, START),
                "Invalid time range."
        );
    }

    @Test
    void failureSameStartAndEndTest() {
        assertFailure(
                createInput("499", -79.3832, 43.6532, START, START),
                "Invalid time range."
        );
    }

    @Test
    void failureNoDataTest() {
        FakeDataAccess dataAccess = new FakeDataAccess(List.of());
        RecordingPresenter presenter = new RecordingPresenter();

        new GetEphemerisInteractor(dataAccess, presenter).execute(createInput("499", -79.3832,
                43.6532, START, END));

        assertNull(presenter.successData);
        assertEquals("No ephemeris data found.", presenter.errorMessage);
        assertEquals(1, dataAccess.callCount);
    }

    @Test
    void failureNullDataTest() {
        FakeDataAccess dataAccess = new FakeDataAccess(null);
        RecordingPresenter presenter = new RecordingPresenter();

        new GetEphemerisInteractor(dataAccess, presenter).execute(createInput("499", -79.3832, 43.6532,
                START, END));

        assertNull(presenter.successData);
        assertEquals("No ephemeris data found.", presenter.errorMessage);
    }

    /**
     * Tests to ensure data retrieval errors are handled and present an error message.
     */
    @Test
    void failureDataAccessExceptionTest() {
        CelestialPositionDataAccessInterface dataAccess = (objectName, location, startTime, endTime) -> {
            throw new IllegalStateException("API unavailable");
        };
        RecordingPresenter presenter = new RecordingPresenter();

        new GetEphemerisInteractor(dataAccess, presenter).execute(
                createInput("499", -79.3832, 43.6532, START, END));

        assertNull(presenter.successData);
        assertEquals("Unable to retrieve ephemeris data.", presenter.errorMessage);
    }

    /**
     * Checks that invalid input triggers the failure view.
     */
    private void assertFailure(GetEphemerisInputData inputData, String expectedError) {

        FakeDataAccess dataAccess = new FakeDataAccess(List.of());
        RecordingPresenter presenter = new RecordingPresenter();

        new GetEphemerisInteractor(dataAccess, presenter).execute(inputData);

        assertEquals(expectedError, presenter.errorMessage);
        assertNull(presenter.successData);
        assertEquals(0, dataAccess.callCount);
    }

    private GetEphemerisInputData createInput(
            String objectName,
            double longitude,
            double latitude,
            Instant startTime,
            Instant endTime) {

        return new GetEphemerisInputData(
                objectName, longitude, latitude,
                startTime, endTime);
    }

    /**
     * Fake DAO to avoid making real API requests.
     */
    private static class FakeDataAccess
            implements CelestialPositionDataAccessInterface {

        private final List<EphemerisData> results;
        private int callCount;

        FakeDataAccess(List<EphemerisData> results) {
            this.results = results;
        }

        @Override
        public List<EphemerisData> getEphemeris(
                String objectName,
                ObserverLocation location,
                Instant startTime,
                Instant endTime) {

            callCount++;
            return results;
        }
    }

    /**
     * Records which output boundary method was called.
     */
    private static class RecordingPresenter
            implements GetEphemerisOutputBoundary {

        private GetEphemerisOutputData successData;
        private String errorMessage;

        @Override
        public void prepareSuccessView(GetEphemerisOutputData outputData) {
            successData = outputData;
        }

        @Override
        public void prepareFailView(String errorMessage) {
            this.errorMessage = errorMessage;
        }
    }
}
