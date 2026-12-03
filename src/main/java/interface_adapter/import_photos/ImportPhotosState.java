package interface_adapter.import_photos;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

public class ImportPhotosState {
    private ImportPhotosStage stage;
    private Map<ImportPhotosStage, String> stageErrors;
    private int importSuccesses;
    private List<String> importFailedPaths;
    private int importTotal;
    private int geocodeTotal;
    private int geocodeSuccesses;
    private int geocodeFails;
    private int geocodeSkips;
    private List<String> modifiedTripNames;
    private List<String> newTripNames;
    private int sortedPhotoCount;

    public ImportPhotosState() {
        stageErrors = new EnumMap<>(ImportPhotosStage.class);
    }

    public ImportPhotosStage getStage() {
        return stage;
    }

    public void setStage(ImportPhotosStage stage) {
        this.stage = stage;
    }

    public String getStageError() {
        return stageErrors.get(stage);
    }

    public void setStageAndError(ImportPhotosStage stage, String error) {
        this.stage = stage;
        stageErrors.put(stage, error);
    }

    public int getImportSuccesses() {
        return importSuccesses;
    }

    public void setImportSuccesses(int count) {
        importSuccesses = count;
    }

    public List<String> getImportFailedPaths() {
        return importFailedPaths;
    }

    public void setImportFailedPaths(List<String> paths) {
        importFailedPaths = paths;
    }

    public int getImportTotal() {
        return importTotal;
    }

    public void setImportTotal(int total) {
        importTotal = total;
    }

    public int getGeocodeTotal() {
        return geocodeTotal;
    }

    public void setGeocodeTotal(int total) {
        geocodeTotal = total;
    }

    public int getGeocodeSuccesses() {
        return geocodeSuccesses;
    }

    public void setGeocodeSuccesses(int count) {
        geocodeSuccesses = count;
    }

    public int getGeocodeSkips() {
        return geocodeSkips;
    }

    public void setGeocodeSkips(int count) {
        geocodeSkips = count;
    }

    public int getGeocodeFails() {
        return geocodeFails;
    }

    public void setGeocodeFails(int count) {
        geocodeFails = count;
    }

    public List<String> getModifiedTripNames() {
        return modifiedTripNames;
    }

    public void setModifiedTripNames(List<String> names) {
        modifiedTripNames = names;
    }

    public List<String> getNewTripNames() {
        return newTripNames;
    }

    public void setNewTripNames(List<String> names) {
        newTripNames = names;
    }

    public int getSortedPhotoCount() {
        return sortedPhotoCount;
    }

    public void setSortedPhotoCount(int count) {
        sortedPhotoCount = count;
    }
}
