package org.accessgraph.data_access;

import org.accessgraph.interface_adapter.VectorTile;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.*;

class VectorTileDecoderTest {
    @Test
    void readsLayersFeaturesAttributesAndShapes() throws IOException {
        VectorTile tile = VectorTileDecoder.decode(TileBytes.sampleTile());

        VectorTile.Layer roads = tile.layer("transportation");
        assertEquals(4096, roads.extent);
        assertEquals(1, roads.features.size());
        VectorTile.Feature road = roads.features.get(0);
        assertEquals(VectorTile.LINE, road.type);
        assertEquals("primary", road.text("class"));
        assertEquals(1, road.number("ramp", 0));
        assertEquals("", road.text("missing"));
        assertEquals(7, road.number("missing", 7));
        // Coordinates are stored as steps from the point before; the decoder adds them back up.
        assertArrayEquals(new int[][]{{2, 2, 2, 10, 10, 10}, {1, 1, 3, 5}}, road.parts);

        VectorTile.Layer places = tile.layer("place");
        assertEquals(256, places.extent);
        VectorTile.Feature town = places.features.get(0);
        assertEquals(VectorTile.POINT, town.type);
        assertEquals("Toronto", town.text("name"));
        assertEquals(-3, town.number("rank", 0));
        assertArrayEquals(new int[][]{{25, 17}}, town.parts);

        VectorTile.Feature lake = tile.layer("water").features.get(0);
        assertEquals(VectorTile.AREA, lake.type);
        // Closing a ring adds no point; the ring is the three corners it was drawn with.
        assertArrayEquals(new int[][]{{0, 0, 8, 0, 8, 8}}, lake.parts);
    }

    @Test
    void aMissingLayerIsEmptyRatherThanAbsent() throws IOException {
        VectorTile tile = VectorTileDecoder.decode(TileBytes.sampleTile());

        assertTrue(tile.layer("building").features.isEmpty());
        assertTrue(VectorTileDecoder.decode(new byte[0]).layer("water").features.isEmpty());
    }

    @Test
    void skipsFieldsItDoesNotKnow() throws IOException {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        // An unknown number, an unknown eight-byte value and an unknown text come before the real content.
        TileBytes.varintField(bytes, 9, 300);
        bytes.write(10 << 3 | 1);
        bytes.write(new byte[8], 0, 8);
        TileBytes.bytesField(bytes, 11, "ignored".getBytes(StandardCharsets.UTF_8));
        bytes.write(TileBytes.sampleTile());

        assertEquals("Toronto", VectorTileDecoder.decode(bytes.toByteArray()).layer("place").features.get(0).text("name"));
    }

    @Test
    void damagedDataIsReportedAsAnInputError() {
        byte[] whole = TileBytes.sampleTile();
        byte[] cutShort = java.util.Arrays.copyOf(whole, whole.length - 5);

        assertThrows(IOException.class, () -> VectorTileDecoder.decode(cutShort));
        assertThrows(IOException.class, () -> VectorTileDecoder.decode(new byte[]{(byte) 0xFF, (byte) 0xFF, (byte) 0xFF,
                (byte) 0xFF, (byte) 0xFF, (byte) 0xFF, (byte) 0xFF, (byte) 0xFF, (byte) 0xFF, (byte) 0xFF, (byte) 0xFF}));
    }
}
