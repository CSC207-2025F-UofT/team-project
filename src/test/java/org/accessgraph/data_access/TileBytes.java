package org.accessgraph.data_access;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;

/** Builds small tiles in the Mapbox Vector Tile format by hand, so tests need no real map data. */
final class TileBytes {
    private static final int POINT = 1;
    private static final int LINE = 2;
    private static final int AREA = 3;

    private TileBytes() { }

    /**
     * A tile with three layers: a road made of two lines, a named town, and a triangular lake.
     */
    static byte[] sampleTile() {
        ByteArrayOutputStream tile = new ByteArrayOutputStream();

        ByteArrayOutputStream roads = new ByteArrayOutputStream();
        bytesField(roads, 1, text("transportation"));
        // Move to (2,2), draw to (2,10) and (10,10); then move to (1,1) and draw to (3,5).
        bytesField(roads, 2, feature(LINE, new int[]{0, 0, 1, 1}, commands(
                moveTo(1), 2, 2, lineTo(2), 0, 8, 8, 0, moveTo(1), -9, -9, lineTo(1), 2, 4)));
        bytesField(roads, 3, text("class"));
        bytesField(roads, 3, text("ramp"));
        bytesField(roads, 4, textValue("primary"));
        bytesField(roads, 4, numberValue(5, 1));
        varintField(roads, 5, 4096);
        bytesField(tile, 3, roads.toByteArray());

        ByteArrayOutputStream places = new ByteArrayOutputStream();
        bytesField(places, 1, text("place"));
        // The attribute names and values follow the feature here, which the format allows.
        bytesField(places, 2, feature(POINT, new int[]{0, 0, 1, 1}, commands(moveTo(1), 25, 17)));
        bytesField(places, 3, text("name"));
        bytesField(places, 3, text("rank"));
        bytesField(places, 4, textValue("Toronto"));
        bytesField(places, 4, numberValue(6, zigzag(-3)));
        varintField(places, 5, 256);
        bytesField(tile, 3, places.toByteArray());

        ByteArrayOutputStream water = new ByteArrayOutputStream();
        bytesField(water, 1, text("water"));
        bytesField(water, 2, feature(AREA, new int[0], commands(moveTo(1), 0, 0, lineTo(2), 8, 0, 0, 8, closePath())));
        bytesField(tile, 3, water.toByteArray());
        return tile.toByteArray();
    }

    static byte[] feature(int type, int[] tags, byte[] shape) {
        ByteArrayOutputStream feature = new ByteArrayOutputStream();
        ByteArrayOutputStream packed = new ByteArrayOutputStream();
        for (int tag : tags) { varint(packed, tag); }
        bytesField(feature, 2, packed.toByteArray());
        varintField(feature, 3, type);
        bytesField(feature, 4, shape);
        return feature.toByteArray();
    }

    /** Drawing commands. Numbers at or above a million are command words; the rest are coordinate steps. */
    static byte[] commands(int... words) {
        ByteArrayOutputStream packed = new ByteArrayOutputStream();
        for (int word : words) {
            if (word >= 1_000_000) { varint(packed, word - 1_000_000); } else { varint(packed, zigzag(word)); }
        }
        return packed.toByteArray();
    }

    static int moveTo(int count) { return 1_000_000 + (count << 3 | 1); }
    static int lineTo(int count) { return 1_000_000 + (count << 3 | 2); }
    static int closePath() { return 1_000_000 + (1 << 3 | 7); }

    static byte[] text(String value) { return value.getBytes(StandardCharsets.UTF_8); }

    static byte[] textValue(String value) {
        ByteArrayOutputStream wrapped = new ByteArrayOutputStream();
        bytesField(wrapped, 1, text(value));
        return wrapped.toByteArray();
    }

    /** A whole-number value: field 5 holds unsigned numbers and field 6 holds zigzag-encoded signed ones. */
    static byte[] numberValue(int field, long encoded) {
        ByteArrayOutputStream wrapped = new ByteArrayOutputStream();
        varintField(wrapped, field, encoded);
        return wrapped.toByteArray();
    }

    static long zigzag(long value) { return (value << 1) ^ (value >> 63); }

    static void varintField(ByteArrayOutputStream out, int field, long value) {
        varint(out, (long) field << 3);
        varint(out, value);
    }

    static void bytesField(ByteArrayOutputStream out, int field, byte[] value) {
        varint(out, (long) field << 3 | 2);
        varint(out, value.length);
        out.write(value, 0, value.length);
    }

    static void varint(ByteArrayOutputStream out, long value) {
        while ((value & ~0x7FL) != 0) {
            out.write((int) (value & 0x7F | 0x80));
            value >>>= 7;
        }
        out.write((int) value);
    }
}
