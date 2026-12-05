package use_case.view_library_map;

import java.util.List;

public class ViewLibraryMapOutputData {

    private final LibraryLocationData matchedLocation;
    private final List<LibraryLocationData> allLocations;

    public ViewLibraryMapOutputData(
            LibraryLocationData matchedLocation,
            List<LibraryLocationData> allLocations) {

        this.matchedLocation = matchedLocation;
        this.allLocations = List.copyOf(allLocations);
    }

    public LibraryLocationData getMatchedLocation() {
        return matchedLocation;
    }

    public List<LibraryLocationData> getAllLocations() {
        return allLocations;
    }
}