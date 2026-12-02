package org.accessgraph.use_case.station_map;

import org.junit.jupiter.api.Test;

import java.util.Locale;

import static org.junit.jupiter.api.Assertions.*;

class MapScaleTest {
    @Test
    void picksTheLargestRoundDistanceThatFits() {
        // About seven metres to the pixel, as over Toronto at zoom 14: 120 pixels cover 829 metres.
        MapScale scale = MapScale.fitting(6.91, 120, false);
        assertEquals("500 m", scale.getLabel());
        assertEquals(500, scale.getMetres());
        assertEquals(500 / 6.91, scale.getPixels(), 1e-9);

        assertEquals("200 m", MapScale.fitting(3.4, 120, false).getLabel());
        assertEquals("1 km", MapScale.fitting(13.8, 120, false).getLabel());
        assertEquals("2 km", MapScale.fitting(27.6, 120, false).getLabel());
        assertEquals("50 km", MapScale.fitting(441, 120, false).getLabel());
        assertEquals("20 m", MapScale.fitting(0.22, 120, false).getLabel());
    }

    @Test
    void theBarNeverOutgrowsItsRoomAndNeverGoesBelowOneMetre() {
        for (double metresPerPixel = 0.02; metresPerPixel < 80000; metresPerPixel *= 1.37) {
            MapScale scale = MapScale.fitting(metresPerPixel, 120, false);
            if (scale.getMetres() > 1) {
                assertTrue(scale.getPixels() <= 120 + 1e-9, metresPerPixel + " gives a bar of " + scale.getPixels());
                // Round distances go 1, 2, 5, so the bar is never less than two fifths of the room it has.
                assertTrue(scale.getPixels() >= 120 * 0.4 - 1e-9, metresPerPixel + " gives a bar of " + scale.getPixels());
            }
            assertTrue(scale.getMetres() >= 1);
        }
        assertEquals("1 m", MapScale.fitting(0.001, 120, false).getLabel());
    }

    @Test
    void measuresInFeetAndMilesWhereThoseAreUsed() {
        // Short distances are in feet, up to a quarter of a mile; from there on they are in miles.
        assertEquals("500 ft", MapScale.fitting(1.7, 120, true).getLabel());
        assertEquals("1000 ft", MapScale.fitting(3, 120, true).getLabel());
        assertEquals("0.25 mi", MapScale.fitting(4, 120, true).getLabel());
        assertEquals("0.5 mi", MapScale.fitting(6.91, 120, true).getLabel());
        assertEquals("1 mi", MapScale.fitting(20, 120, true).getLabel());
        assertEquals("5 mi", MapScale.fitting(100, 120, true).getLabel());
        MapScale mile = MapScale.fitting(20, 120, true);
        assertEquals(1609.344, mile.getMetres(), 1e-9);
        assertEquals(1609.344 / 20, mile.getPixels(), 1e-9);

        assertTrue(MapScale.usesMiles(Locale.US));
        assertTrue(MapScale.usesMiles(Locale.UK));
        assertFalse(MapScale.usesMiles(Locale.CANADA));
        assertFalse(MapScale.usesMiles(Locale.FRANCE));
    }

    @Test
    void refusesAScaleThatMakesNoSense() {
        assertThrows(IllegalArgumentException.class, () -> MapScale.fitting(0, 120, false));
        assertThrows(IllegalArgumentException.class, () -> MapScale.fitting(5, 0, false));
        assertThrows(IllegalArgumentException.class, () -> MapScale.fitting(Double.NaN, 120, false));
    }

    @Test
    void theViewKnowsHowMuchGroundAPixelCovers() {
        // At the equator and zoom 0 the whole 40,075 km of it is 256 pixels wide.
        assertEquals(40_075_016.686 / 256, MapViewport.centered(0, 0, 0, 256, 256).metresPerPixel(), 1e-6);
        // Each zoom level halves it, and it shrinks with the cosine of the latitude.
        double toronto = MapViewport.centered(43.652, -79.383, 14, 900, 600).metresPerPixel();
        assertEquals(40_075_016.686 / 256 / 16384 * Math.cos(Math.toRadians(43.652)), toronto, 1e-6);
        assertEquals(toronto / 2, MapViewport.centered(43.652, -79.383, 15, 900, 600).metresPerPixel(), 1e-6);
    }
}
