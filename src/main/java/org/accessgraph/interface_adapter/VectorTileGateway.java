package org.accessgraph.interface_adapter;

import java.io.IOException;

/**
 * Supplies the raw map data for one Web Mercator tile, at zoom levels up to {@link VectorTile#MAX_ZOOM}.
 * Implementations may block and are called off the UI thread.
 */
public interface VectorTileGateway {
    VectorTile tile(int zoom, int x, int y) throws IOException, InterruptedException;
}
