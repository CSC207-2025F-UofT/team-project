package org.accessgraph.data_access;

import org.accessgraph.entity.GeoPosition;
import org.accessgraph.use_case.station_map.LocationGateway;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.PipedInputStream;
import java.io.PipedOutputStream;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Base64;
import java.util.List;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;

class SystemLocationGatewayTest {
    private final BlockingQueue<Object> heard = new LinkedBlockingQueue<>();
    private final LocationGateway.Listener listener = new LocationGateway.Listener() {
        @Override public void onPosition(GeoPosition position) { heard.add(position); }
        @Override public void onFailure(LocationGateway.Failure failure) { heard.add(failure); }
    };

    @Test
    void turnsTheHelpersLinesIntoPositions() throws Exception {
        FakeHelper helper = new FakeHelper();
        SystemLocationGateway gateway = new SystemLocationGateway(() -> helper, null);
        gateway.start(listener);

        helper.say("WAITING");
        helper.say("FIX 43.6453 -79.3806 25.5 1794000000000");
        GeoPosition fix = (GeoPosition) heard.poll(5, TimeUnit.SECONDS);
        assertEquals(43.6453, fix.getLatitude());
        assertEquals(-79.3806, fix.getLongitude());
        assertEquals(25.5, fix.getAccuracyMetres());
        assertEquals(Instant.ofEpochMilli(1794000000000L), fix.getObservedAt());

        // Lines that are not a possible position are passed over without ending the session.
        helper.say("FIX 143.6 -79.38 25 1794000000000");
        helper.say("FIX north west 25 soon");
        helper.say("FIX 43.6 -79.4");
        helper.say("something unexpected");
        helper.say("UNAVAILABLE");
        assertEquals(LocationGateway.Failure.UNAVAILABLE, heard.poll(5, TimeUnit.SECONDS));
        helper.say("FIX 43.7 -79.4 0 1794000001000");
        assertEquals(43.7, ((GeoPosition) heard.poll(5, TimeUnit.SECONDS)).getLatitude());
        gateway.stop();
    }

    @Test
    void reportsThatTheSystemDeniesLocationAndEndsTheHelper() throws Exception {
        FakeHelper helper = new FakeHelper();
        new SystemLocationGateway(() -> helper, null).start(listener);

        helper.say("DENIED");

        assertEquals(LocationGateway.Failure.PERMISSION_DENIED, heard.poll(5, TimeUnit.SECONDS));
        assertTrue(helper.ended.await(5, TimeUnit.SECONDS));
    }

    @Test
    void reportsAHelperThatEndsByItself() throws Exception {
        FakeHelper helper = new FakeHelper();
        new SystemLocationGateway(() -> helper, null).start(listener);

        helper.finish();

        assertEquals(LocationGateway.Failure.STOPPED, heard.poll(5, TimeUnit.SECONDS));
    }

    @Test
    void stoppingEndsTheHelperQuietly() throws Exception {
        FakeHelper helper = new FakeHelper();
        SystemLocationGateway gateway = new SystemLocationGateway(() -> helper, null);
        gateway.start(listener);
        helper.say("FIX 43.6453 -79.3806 25.5 1794000000000");
        assertNotNull(heard.poll(5, TimeUnit.SECONDS));

        gateway.stop();

        assertTrue(helper.ended.await(5, TimeUnit.SECONDS));
        assertNull(heard.poll(300, TimeUnit.MILLISECONDS), "Stopping on purpose is not a failure.");
    }

    @Test
    void startingAgainReplacesTheHelper() throws Exception {
        FakeHelper first = new FakeHelper();
        FakeHelper second = new FakeHelper();
        List<FakeHelper> helpers = new java.util.ArrayList<>(List.of(first, second));
        SystemLocationGateway gateway = new SystemLocationGateway(() -> helpers.remove(0), null);
        gateway.start(listener);
        gateway.start(listener);

        assertTrue(first.ended.await(5, TimeUnit.SECONDS));
        second.say("FIX 43.6453 -79.3806 25.5 1794000000000");
        assertNotNull(heard.poll(5, TimeUnit.SECONDS));
        gateway.stop();
    }

    @Test
    void aSystemWithoutAHelperSaysSo() {
        assertNull(SystemLocationGateway.launcherFor("Linux"));
        assertNull(SystemLocationGateway.settingsFor("Linux"));
        assertThrows(IOException.class, () -> new SystemLocationGateway(null, null).start(listener));
    }

    @Test
    void knowsEachSystemsHelperAndSettingsPage() {
        assertNotNull(SystemLocationGateway.launcherFor("Windows 11"));
        assertNotNull(SystemLocationGateway.launcherFor("Mac OS X"));
        assertEquals(URI.create("ms-settings:privacy-location"), SystemLocationGateway.settingsFor("Windows 11"));
        assertEquals("x-apple.systempreferences", SystemLocationGateway.settingsFor("Mac OS X").getScheme());
        assertEquals(URI.create("ms-settings:privacy-location"),
                new SystemLocationGateway(null, SystemLocationGateway.settingsFor("Windows 10")).settings());
    }

    @Test
    void handsTheWindowsHelperOverEncodedAndTellsItWhichProcessToWatch() {
        List<String> command = SystemLocationGateway.windowsCommand("$application = PARENT_PID", 4242);

        assertTrue(command.get(0).toLowerCase(java.util.Locale.ROOT).endsWith("powershell.exe"));
        assertTrue(command.containsAll(List.of("-NoProfile", "-NonInteractive", "-EncodedCommand")));
        String script = new String(Base64.getDecoder().decode(command.get(command.size() - 1)),
                StandardCharsets.UTF_16LE);
        assertEquals("$application = 4242", script);
    }

    @Test
    void theHelpersShipWithTheApplicationAndNeverUseABrowser() throws IOException {
        for (String name : List.of("windows.ps1", "macos.js")) {
            try (InputStream stream = SystemLocationGateway.class.getResourceAsStream("/location/" + name)) {
                assertNotNull(stream, name);
                String script = new String(stream.readAllBytes(), StandardCharsets.UTF_8);
                assertTrue(script.contains("FIX") && script.contains("DENIED"), name);
                assertFalse(script.contains("http"), name);
            }
        }
    }

    /** Stands in for the helper process: the test writes the lines the helper would print. */
    private static final class FakeHelper extends Process {
        private final PipedOutputStream lines = new PipedOutputStream();
        private final PipedInputStream output;
        private final java.util.concurrent.CountDownLatch ended = new java.util.concurrent.CountDownLatch(1);

        FakeHelper() throws IOException { output = new PipedInputStream(lines); }

        void say(String line) throws IOException {
            lines.write((line + "\n").getBytes(StandardCharsets.UTF_8));
            lines.flush();
        }

        void finish() throws IOException { lines.close(); }

        @Override public OutputStream getOutputStream() { return OutputStream.nullOutputStream(); }
        @Override public InputStream getInputStream() { return output; }
        @Override public InputStream getErrorStream() { return new ByteArrayInputStream(new byte[0]); }
        @Override public int waitFor() throws InterruptedException {
            ended.await();
            return 0;
        }
        @Override public int exitValue() {
            if (ended.getCount() > 0) { throw new IllegalThreadStateException(); }
            return 0;
        }
        @Override public void destroy() {
            ended.countDown();
            try {
                lines.close();
            } catch (IOException ignored) {
                // Already closed.
            }
        }
        @Override public Process destroyForcibly() {
            destroy();
            return this;
        }
    }
}
