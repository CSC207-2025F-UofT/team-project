package data_access;

import entity.Library;
import entity.LibraryLocation;
import use_case.view_library_map.LibraryLocationData;
import use_case.view_library_map.LibraryLocationDataAccessInterface;

import java.util.List;

public class LibraryLocationDataAccessObject
        implements LibraryLocationDataAccessInterface {

    private final List<LibraryLocationData> locations = List.of(
                    new LibraryLocation(
                            Library.ROBARTS,
                            "130 St. George Street",
                            43.66444, -79.39944),

                    new LibraryLocation(
                            Library.GERSTEIN,
                            "9 King's College Circle",
                            43.66198, -79.39420),

                    new LibraryLocation(
                            Library.GRAHAM,
                            "3 Devonshire Place",
                            43.66530, -79.39677),

                    new LibraryLocation(
                            Library.EMMANUEL,
                            "75 Queen's Park Crescent East",
                            43.66716, -79.39300),

                    new LibraryLocation(
                            Library.UC,
                            "15 King's College Circle",
                            43.66253, -79.39513),

                    new LibraryLocation(
                            Library.THOMAS_FISHER,
                            "120 St. George Street",
                            43.66417, -79.39889)
            ).stream()
            .map(location -> new LibraryLocationData(location.getLibrary().name(),
                    location.getLibrary().getDisplayName(), location.getAddress(),
                    location.getLatitude(), location.getLongitude()))
            .toList();

    @Override
    public LibraryLocationData findByLibrary(String libraryId) {
        for (LibraryLocationData location : locations) {
            if (location.libraryId().equals(libraryId)) {
                return location;
            }
        }
        return null;
    }

    @Override
    public List<LibraryLocationData> getAllLocations() {
        return locations;
    }
}
