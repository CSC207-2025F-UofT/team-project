package use_case.view_library_map;

/** The location fields needed by the library map. */
public record LibraryLocationData(String libraryId, String libraryName, String address,
                                  double latitude, double longitude) {
}

