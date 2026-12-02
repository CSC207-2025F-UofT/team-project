package use_case.view_library_map;

import entity.Library;
import entity.LibraryLocation;

import java.util.List;

public interface LibraryLocationDataAccessInterface {

    LibraryLocation findByLibrary(Library library);

    List<LibraryLocation> getAllLocations();
}
