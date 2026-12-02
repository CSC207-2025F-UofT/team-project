package org.accessgraph.use_case.find_station;

import org.accessgraph.entity.Station;

import java.io.IOException;
import java.util.List;

/** Every station the application knows about, accessible or not. */
public interface StationDirectory {
    List<Station> stations() throws IOException;
}
