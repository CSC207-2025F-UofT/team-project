package use_case.import_photos;

import java.util.ArrayList;
import java.util.List;

public class ImportPhotosTripOutputData {
    private final int sortedPhotoCount;
    private final List<String> modifiedTripNames;
    private final List<String> newTripNames;

    public ImportPhotosTripOutputData(int sortedPhotoCount, List<String> modifiedTripNames, List<String> tripNames) {
        this.sortedPhotoCount = sortedPhotoCount;
        this.modifiedTripNames = modifiedTripNames;
        this.newTripNames = tripNames;
    }

    public ImportPhotosTripOutputData() {
        this(0, List.of(), List.of());
    }

    public int getSortedPhotoCount() {
        return sortedPhotoCount;
    }

    public List<String> getModifiedTripNames() {
        return modifiedTripNames;
    }

    public List<String> getNewTripNames() {
        return newTripNames;
    }
}
