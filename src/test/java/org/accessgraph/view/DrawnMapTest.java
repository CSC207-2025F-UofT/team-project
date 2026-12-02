package org.accessgraph.view;

import org.accessgraph.interface_adapter.VectorTile;
import org.accessgraph.use_case.station_map.MapViewport;
import org.junit.jupiter.api.Test;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;

/** The map this application draws itself: the ground of a tile, and the names laid over it. */
class DrawnMapTest {
    private static final int EXTENT = 4096;
    private static final int ZOOM = 14;
    private static final int X = 4578;
    private static final int Y = 5979;

    @Test
    void paintsLandWaterGreenSpaceAndRoads() {
        BufferedImage image = TilePainter.paint(ground(), ZOOM, X, Y, ZOOM, X, Y, 256, MapStyle.LIGHT);

        assertEquals(256, image.getWidth());
        assertEquals(MapStyle.LIGHT.water, new Color(image.getRGB(32, 128)), "the lake fills the left quarter");
        assertEquals(MapStyle.LIGHT.green, new Color(image.getRGB(224, 32)), "the park is in the top right corner");
        assertEquals(MapStyle.LIGHT.land, new Color(image.getRGB(128, 40)));
        assertEquals(MapStyle.LIGHT.road, new Color(image.getRGB(160, 128)), "the main road runs across the middle");
        assertEquals(MapStyle.LIGHT.land, new Color(image.getRGB(160, 200)), "an alley is too small for this zoom");
    }

    @Test
    void theSameDataDrawsInDarkColours() {
        BufferedImage image = TilePainter.paint(ground(), ZOOM, X, Y, ZOOM, X, Y, 256, MapStyle.DARK);

        assertEquals(MapStyle.DARK.water, new Color(image.getRGB(32, 128)));
        assertEquals(MapStyle.DARK.land, new Color(image.getRGB(128, 40)));
        assertEquals(MapStyle.DARK.road, new Color(image.getRGB(160, 128)));
    }

    @Test
    void closerTilesEnlargeTheirPartOfTheData() {
        // Two levels in, each tile shows a sixteenth of the square. The top right one is all park.
        BufferedImage park = TilePainter.paint(ground(), ZOOM, X, Y, ZOOM + 2, 4 * X + 3, 4 * Y, 384, MapStyle.LIGHT);
        BufferedImage lake = TilePainter.paint(ground(), ZOOM, X, Y, ZOOM + 2, 4 * X, 4 * Y + 3, 384, MapStyle.LIGHT);

        assertEquals(384, park.getWidth());
        assertEquals(MapStyle.LIGHT.green, new Color(park.getRGB(192, 192)));
        assertEquals(MapStyle.LIGHT.water, new Color(lake.getRGB(192, 192)));
        // Close in, the alley that was left out before is drawn.
        BufferedImage alley = TilePainter.paint(ground(), ZOOM, X, Y, ZOOM + 2, 4 * X + 2, 4 * Y + 3, 256, MapStyle.LIGHT);
        assertEquals(MapStyle.LIGHT.road, new Color(alley.getRGB(128, 32)));
    }

    @Test
    void oneSquareOfDataServesEveryTileDrawnFromIt() throws Exception {
        AtomicInteger fetched = new AtomicInteger();
        DrawnTiles tiles = new DrawnTiles((zoom, x, y) -> {
            fetched.incrementAndGet();
            assertEquals(List.of(ZOOM, X, Y), List.of(zoom, x, y));
            return ground();
        }, 256);

        // Tiles one level closer than the data, and tiles closer still, all come from the same square.
        tiles.tile(ZOOM + 1, 2 * X, 2 * Y);
        tiles.tile(ZOOM + 1, 2 * X + 1, 2 * Y + 1);
        tiles.tile(ZOOM + 4, 16 * X + 9, 16 * Y + 2);

        assertEquals(1, fetched.get());
        assertEquals(13, DrawnTiles.dataZoom(14));
        assertEquals(14, DrawnTiles.dataZoom(19));
        assertEquals(0, DrawnTiles.dataZoom(0));
        assertNotNull(tiles.names(ZOOM, X, Y));
        assertNull(tiles.names(ZOOM, X + 1, Y));
    }

    @Test
    void keepsLandmarksAndLeavesOutEverydayPlaces() {
        MapLabels.Sheet sheet = MapLabels.read(named(), ZOOM, X, Y);
        List<String> names = new ArrayList<>();
        for (MapLabels.Label label : sheet.labels) { names.add(label.text); }

        assertTrue(names.containsAll(List.of("Toronto", "The Annex", "Mount Sinai Hospital", "Queen's Park",
                "Bloor Street West", "Billy Bishop Airport")), names.toString());
        assertFalse(names.contains("Corner Café"), "cafés are left out");
        assertFalse(names.contains("Walk-in Clinic"), "only hospitals are marked, not every clinic");
        assertFalse(names.contains("Elsewhere"), "a name outside its own square belongs to the next one");
        assertFalse(names.contains("Back Lane Footpath"), "footpaths are not named");
        assertFalse(names.contains("Rooftop Helipad"), "an airfield without an airline code is not an airport");

        Map<String, MapLabels.Mark> marks = new HashMap<>();
        for (MapLabels.Label label : sheet.labels) { marks.put(label.text, label.mark); }
        assertEquals(MapLabels.Mark.HEALTH, marks.get("Mount Sinai Hospital"));
        assertEquals(MapLabels.Mark.PARK, marks.get("Queen's Park"));
        assertEquals(MapLabels.Mark.AIRPORT, marks.get("Billy Bishop Airport"));
        assertNull(marks.get("The Annex"));
        assertEquals(List.of("401"), names.stream().filter(name -> name.matches("\\d+")).collect(Collectors.toList()),
                "a numbered highway gets a plate with its number");
    }

    @Test
    void drawsLandmarksOverTheMapAndKeepsClearOfReservedRoom() throws Exception {
        DrawnTiles tiles = new DrawnTiles((zoom, x, y) -> named(), 256);
        tiles.tile(ZOOM + 2, 4 * X + 2, 4 * Y + 2);
        MapLabels labels = new MapLabels(tiles);
        // A view two levels in from the data, centred on the hospital in the middle of the square.
        double world = MapViewport.TILE_SIZE * Math.pow(2, ZOOM + 2);
        double centreX = (X + 0.5) / Math.pow(2, ZOOM) * world;
        double centreY = (Y + 0.5) / Math.pow(2, ZOOM) * world;
        MapViewport view = MapViewport.centered(latitude(centreY / world), longitude(centreX / world), ZOOM + 2, 600, 400);

        BufferedImage open = canvas();
        paint(labels, open, view, List.of());
        // The disc is centred on the place; just off its middle, clear of the white cross, it shows its colour.
        assertEquals(MapStyle.LIGHT.healthMark, new Color(open.getRGB(300 - 5, 200 - 5)));
        assertTrue(inked(open, 314, 190, 120, 20), "the name stands to the right of the disc");

        BufferedImage blocked = canvas();
        paint(labels, blocked, view, List.of(new java.awt.Rectangle(280, 180, 40, 40)));
        assertFalse(inked(blocked, 280, 180, 160, 40), "nothing is drawn where room was reserved");

        tiles.setStyle(MapStyle.DARK);
        BufferedImage dark = canvas();
        paint(labels, dark, view, List.of());
        assertEquals(MapStyle.DARK.healthMark, new Color(dark.getRGB(300 - 5, 200 - 5)));
    }

    private static BufferedImage canvas() {
        BufferedImage image = new BufferedImage(600, 400, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = image.createGraphics();
        g.setColor(Color.BLACK);
        g.fillRect(0, 0, 600, 400);
        g.dispose();
        return image;
    }

    private static void paint(MapLabels labels, BufferedImage image, MapViewport view, List<java.awt.Rectangle> reserved) {
        Graphics2D g = image.createGraphics();
        try {
            labels.paint(g, view, reserved, 10_000_000_000L);
        } finally {
            g.dispose();
        }
    }

    /** Whether anything was drawn in a part of a picture that started out black. */
    private static boolean inked(BufferedImage image, int left, int top, int width, int height) {
        for (int y = top; y < top + height; y++) {
            for (int x = left; x < left + width; x++) {
                if ((image.getRGB(x, y) & 0xFFFFFF) != 0) { return true; }
            }
        }
        return false;
    }

    private static double longitude(double fraction) { return fraction * 360 - 180; }

    private static double latitude(double fraction) {
        return Math.toDegrees(Math.atan(Math.sinh(Math.PI * (1 - 2 * fraction))));
    }

    /** A lake down the left, a park in the top right, a main road across the middle and an alley below it. */
    private static VectorTile ground() {
        Map<String, VectorTile.Layer> layers = new HashMap<>();
        layers.put("water", layer(area("class", "lake", 0, 0, 1024, 0, 1024, EXTENT, 0, EXTENT)));
        layers.put("landcover", layer(area("class", "grass", 3072, 0, EXTENT, 0, EXTENT, 1024, 3072, 1024)));
        layers.put("transportation", layer(line("class", "primary", 1024, 2048, EXTENT, 2048),
                line("class", "service", 1024, 3200, EXTENT, 3200)));
        return new VectorTile(layers);
    }

    private static VectorTile named() {
        Map<String, VectorTile.Layer> layers = new HashMap<>();
        layers.put("place", layer(point(Map.of("class", "city", "name", "Toronto", "rank", 2L), 1000, 1000),
                point(Map.of("class", "neighbourhood", "name", "The Annex", "rank", 14L), 3000, 600),
                point(Map.of("class", "neighbourhood", "name", "Elsewhere", "rank", 15L), -200, 600)));
        layers.put("poi", layer(
                point(Map.of("class", "hospital", "subclass", "hospital", "name", "Mount Sinai Hospital", "rank", 5L), 2048, 2048),
                point(Map.of("class", "hospital", "subclass", "clinic", "name", "Walk-in Clinic", "rank", 1L), 2100, 2100),
                point(Map.of("class", "cafe", "subclass", "cafe", "name", "Corner Café", "rank", 1L), 2000, 2200),
                point(Map.of("class", "park", "subclass", "park", "name", "Queen's Park", "rank", 2L), 3000, 3000)));
        layers.put("aerodrome_label", layer(
                point(Map.of("class", "other", "name", "Billy Bishop Airport", "iata", "YTZ"), 500, 3500),
                point(Map.of("class", "other", "name", "Rooftop Helipad"), 600, 3600)));
        layers.put("transportation_name", layer(
                line(Map.of("class", "primary", "name", "Bloor Street West"), 0, 400, EXTENT, 400),
                line(Map.of("class", "path", "name", "Back Lane Footpath"), 0, 800, EXTENT, 800),
                line(Map.of("class", "motorway", "name", "Highway 401", "ref", "401"), 0, 3900, EXTENT, 3900)));
        return new VectorTile(layers);
    }

    private static VectorTile.Layer layer(VectorTile.Feature... features) {
        return new VectorTile.Layer(EXTENT, List.of(features));
    }

    private static VectorTile.Feature area(String key, String value, int... ring) {
        return new VectorTile.Feature(VectorTile.AREA, Map.of(key, value), new int[][]{ring});
    }

    private static VectorTile.Feature line(String key, String value, int... points) {
        return line(Map.of(key, value), points);
    }

    private static VectorTile.Feature line(Map<String, Object> tags, int... points) {
        return new VectorTile.Feature(VectorTile.LINE, tags, new int[][]{points});
    }

    private static VectorTile.Feature point(Map<String, Object> tags, int x, int y) {
        return new VectorTile.Feature(VectorTile.POINT, tags, new int[][]{{x, y}});
    }
}
