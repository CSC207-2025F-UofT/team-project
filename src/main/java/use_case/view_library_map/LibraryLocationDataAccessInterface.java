package use_case.view_library_map;

import java.util.List;

public interface LibraryLocationDataAccessInterface {

    LibraryLocationData findByLibrary(String libraryId);

    List<LibraryLocationData> getAllLocations();
}
