package org.accessgraph.use_case.station_map;

import org.accessgraph.entity.GeoPosition;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/** A view of the map turned so that a direction other than north is at the top. */
class MapViewportTurnTest {
    private static final double LATITUDE = 43.652;
    private static final double LONGITUDE = -79.383;
    private final MapViewport north = MapViewport.centered(LATITUDE, LONGITUDE, 14, 900, 600);

    @Test
    void turningKeepsTheMiddleInPlaceAndSwingsEverythingElseAroundIt() {
        MapViewport east = north.turned(90);

        assertEquals(90, east.getBearing());
        MapViewport.Pixel middle = east.screenPoint(LATITUDE, LONGITUDE);
        assertEquals(450, middle.x, 1e-6);
        assertEquals(300, middle.y, 1e-6);
        // With east at the top, a place to the east of the middle is above it, and one to the north is to the left.
        MapViewport.Pixel eastward = east.screenPoint(LATITUDE, LONGITUDE + 0.01);
        assertEquals(450, eastward.x, 1e-6);
        assertTrue(eastward.y < 300);
        MapViewport.Pixel northward = east.screenPoint(LATITUDE + 0.01, LONGITUDE);
        assertEquals(300, northward.y, 1e-6);
        assertTrue(northward.x < 450);
        // The distance from the middle is what it was before the turn.
        MapViewport.Pixel before = north.screenPoint(LATITUDE, LONGITUDE + 0.01);
        assertEquals(before.x - 450, 300 - eastward.y, 1e-6);

        // South at the top puts everything on the opposite side of the middle.
        MapViewport.Pixel flipped = north.turned(180).screenPoint(LATITUDE + 0.01, LONGITUDE + 0.01);
        MapViewport.Pixel upright = north.screenPoint(LATITUDE + 0.01, LONGITUDE + 0.01);
        assertEquals(900 - upright.x, flipped.x, 1e-6);
        assertEquals(600 - upright.y, flipped.y, 1e-6);
    }

    @Test
    void directionsAreKeptBetweenNorthAndAFullTurn() {
        assertEquals(0, north.getBearing());
        assertSame(north, north.turned(0));
        assertSame(north, north.turned(360));
        assertEquals(10, north.turned(370).getBearing(), 1e-9);
        assertEquals(270, north.turned(-90).getBearing(), 1e-9);
        assertEquals(0, north.turned(359.9999999999).getBearing());
    }

    @Test
    void draggingMovesTheMapWithThePointerWhicheverWayItIsTurned() {
        for (double bearing : new double[]{0, 37, 90, 200, 315}) {
            MapViewport view = north.turned(bearing);
            MapViewport.Pixel before = view.screenPoint(LATITUDE + 0.004, LONGITUDE - 0.007);

            MapViewport.Pixel after = view.pan(50, -20).screenPoint(LATITUDE + 0.004, LONGITUDE - 0.007);

            assertEquals(before.x + 50, after.x, 1e-6, "at " + bearing);
            assertEquals(before.y - 20, after.y, 1e-6, "at " + bearing);
            assertEquals(bearing, view.pan(50, -20).getBearing());
        }
    }

    @Test
    void zoomingKeepsThePlaceUnderThePointerStillOnATurnedMap() {
        MapViewport view = north.turned(120);
        // Find the place that is under the point (200, 150), by seeing where a zoom about it leaves things.
        MapViewport closer = view.zoomTo(16, 200, 150);

        assertEquals(120, closer.getBearing());
        assertEquals(16, closer.getZoom());
        // A place a little way off moves four times as far from the pointer, in the same direction.
        MapViewport.Pixel before = view.screenPoint(LATITUDE + 0.002, LONGITUDE + 0.003);
        MapViewport.Pixel after = closer.screenPoint(LATITUDE + 0.002, LONGITUDE + 0.003);
        assertEquals((before.x - 200) * 4, after.x - 200, 1e-6);
        assertEquals((before.y - 150) * 4, after.y - 150, 1e-6);
    }

    @Test
    void aTurnedViewReachesFurtherOverTheMap() {
        assertEquals(north.getLeft(), north.getReachLeft(), 1e-9);
        assertEquals(north.getTop(), north.getReachTop(), 1e-9);
        assertEquals(900, north.getReachWidth(), 1e-9);
        assertEquals(600, north.getReachHeight(), 1e-9);

        // A quarter turn swaps how far it reaches across and down, about the same middle.
        MapViewport east = north.turned(90);
        assertEquals(600, east.getReachWidth(), 1e-6);
        assertEquals(900, east.getReachHeight(), 1e-6);
        assertEquals(north.getLeft() + 450, east.getReachLeft() + east.getReachWidth() / 2, 1e-6);

        // Halfway between, it reaches the same distance both ways: far enough to cover its own corners.
        MapViewport slant = north.turned(45);
        assertEquals(1500 / Math.sqrt(2), slant.getReachWidth(), 1e-6);
        assertEquals(1500 / Math.sqrt(2), slant.getReachHeight(), 1e-6);
        // Left and top still say where the map lies before it is turned.
        assertEquals(north.getLeft(), slant.getLeft(), 1e-9);
        MapViewport.Pixel corner = slant.place(slant.getReachLeft() - slant.getLeft(), slant.getReachTop() - slant.getTop());
        assertTrue(corner.x < 0 || corner.y < 0, "the reach goes past the screen's own edges");
    }

    @Test
    void aGlideBetweenTwoViewsTurnsTheShorterWayRound() {
        MapViewport from = north.turned(350);
        MapViewport to = north.turned(10);

        assertEquals(0, from.toward(to, 0.5).getBearing(), 1e-9);
        assertEquals(355, from.toward(to, 0.25).getBearing(), 1e-9);
        assertEquals(5, from.toward(to, 0.75).getBearing(), 1e-9);
        assertEquals(45, north.toward(north.turned(90), 0.5).getBearing(), 1e-9);
        assertEquals(315, north.toward(north.turned(270), 0.5).getBearing(), 1e-9);
        assertSame(to, from.toward(to, 1));
    }

    @Test
    void framingOnATurnedViewStillShowsTheWholeBoxInsideItsMargins() {
        for (double bearing : new double[]{0, 30, 90, 225}) {
            MapViewport framed = north.turned(bearing).framing(43.6661, -79.4113, 43.7064, -79.3857, 300, 50, 50, 50, 16);

            assertEquals(bearing, framed.getBearing());
            for (double[] corner : new double[][]{{43.6661, -79.4113}, {43.6661, -79.3857}, {43.7064, -79.4113},
                    {43.7064, -79.3857}}) {
                MapViewport.Pixel at = framed.screenPoint(corner[0], corner[1]);
                assertTrue(at.x >= 299.5 && at.x <= 850.5 && at.y >= 49.5 && at.y <= 550.5,
                        "at " + bearing + " a corner is at " + at.x + ", " + at.y);
            }
            // The middle of the box is in the middle of the clear space.
            MapViewport.Pixel middle = framed.screenPoint(latitudeBetween(43.6661, 43.7064), (-79.4113 - 79.3857) / 2);
            assertEquals(575, middle.x, 0.5);
            assertEquals(300, middle.y, 0.5);
        }
    }

    @Test
    void theSessionTurnsTheMapAndKeepsTheTurnWhenItCentersOnTheDevice() {
        Instant now = Instant.parse("2026-11-28T15:00:00Z");
        MapSession session = new MapSession(List.of());
        session.turn(60);
        assertEquals(60, session.getViewport().getBearing());

        assertTrue(session.accept(new GeoPosition(43.6453, -79.3806, 12, now), now));
        assertEquals(16, session.getViewport().getZoom());
        assertEquals(60, session.getViewport().getBearing(), "finding the device does not turn the map back");

        session.reset(900, 600);
        assertEquals(0, session.getViewport().getBearing());
    }

    /** The latitude drawn halfway between two others, which on this map is not quite their average. */
    private static double latitudeBetween(double south, double north) {
        double a = Math.log(Math.tan(Math.PI / 4 + Math.toRadians(south) / 2));
        double b = Math.log(Math.tan(Math.PI / 4 + Math.toRadians(north) / 2));
        return Math.toDegrees(2 * Math.atan(Math.exp((a + b) / 2)) - Math.PI / 2);
    }
}
