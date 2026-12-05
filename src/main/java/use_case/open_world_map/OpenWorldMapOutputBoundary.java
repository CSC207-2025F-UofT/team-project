package use_case.open_world_map;

import java.util.Map;

public interface OpenWorldMapOutputBoundary {
    void openMap(Map<String, CountryStampSummary> countries);

    void requireLogin();
}
