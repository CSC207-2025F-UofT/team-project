package interface_adapter.get_ephemeris;

import org.junit.jupiter.api.Test;
import use_case.get_ephemeris.GetEphemerisInputData;

import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class GetEphemerisControllerTest {

    @Test
    void convertsSelectedTimeZonesToInstants() {
        final AtomicReference<GetEphemerisInputData> capturedInput = new AtomicReference<>();
        final GetEphemerisController controller = new GetEphemerisController(capturedInput::set);
        final ZonedDateTime startTime = ZonedDateTime.of(
                2026, 12, 3, 10, 15, 30, 0, ZoneId.of("America/Los_Angeles"));
        final ZonedDateTime endTime = ZonedDateTime.of(
                2026, 12, 4, 18, 45, 50, 0, ZoneId.of("Europe/Paris"));

        controller.execute("Mars", 12.5, -8.25, startTime, endTime);

        assertEquals(startTime.toInstant(), capturedInput.get().getStartTime());
        assertEquals(endTime.toInstant(), capturedInput.get().getEndTime());
        assertEquals(12.5, capturedInput.get().getLocation().getLongitude());
        assertEquals(-8.25, capturedInput.get().getLocation().getLatitude());
    }
}