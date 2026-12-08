package use_case.look_up_place_name;

import java.util.Optional;

// Finds a human-readable place name for a position (reverse geocoding); implemented in data_access.
public interface PlaceNameDataAccessInterface {

    // Empty if no name could be found, e.g. in the ocean or when offline.
    Optional<String> findPlaceName(double latitude, double longitude);
}
