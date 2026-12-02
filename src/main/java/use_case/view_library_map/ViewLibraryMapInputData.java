package use_case.view_library_map;

import entity.Library;

public class ViewLibraryMapInputData {

    private final Library matchedLibrary;

    public ViewLibraryMapInputData(Library matchedLibrary) {
        this.matchedLibrary = matchedLibrary;
    }

    public Library getMatchedLibrary() {
        return matchedLibrary;
    }
}
