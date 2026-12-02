package use_case.view_library_map;

import entity.LibraryLocation;

import java.util.List;

public class ViewLibraryMapOutputData {

    private final LibraryLocation matchedLocation;
    private final List<LibraryLocation> allLocations;

    public ViewLibraryMapOutputData(
            LibraryLocation matchedLocation,
            List<LibraryLocation> allLocations) {

        this.matchedLocation = matchedLocation;
        this.allLocations = List.copyOf(allLocations);
    }

    public LibraryLocation getMatchedLocation() {
        return matchedLocation;
    }

    public List<LibraryLocation> getAllLocations() {
        return allLocations;
    }
}