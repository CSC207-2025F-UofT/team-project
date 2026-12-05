package use_case.view_library_map;

public class ViewLibraryMapInputData {

    private final String libraryId;

    public ViewLibraryMapInputData(String libraryId) {
        this.libraryId = libraryId;
    }

    public String getLibraryId() {
        return libraryId;
    }
}
