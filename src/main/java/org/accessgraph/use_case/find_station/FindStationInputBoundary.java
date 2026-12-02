package org.accessgraph.use_case.find_station;

/** Looking a station up by name, and opening what is known about one. */
public interface FindStationInputBoundary {
    /** Lists the stations whose names match what has been typed so far. */
    void search(String query);

    /** Shows what is known about one station. */
    void choose(String stationId);

    /** Puts the search away: no matches and no station shown. */
    void dismiss();
}
